"""Load a Spatial Lyrics v0.1.19 motion recording without writing merge code.

Install once: python -m pip install pandas
Example:
    from analysis.load_motion import load_session
    session = load_session("config/spatial-lyrics-motion/<session-directory>")
    frames = session.samples.query("source == 'frame'")
    glides = frames.query("movement_mode == 'elytra_flight'")
    print(glides[["t_s", "yaw", "pitch", "vx_blocks_s", "scope"]].head())

All joins use only past observations; no future context is leaked.
"""
from __future__ import annotations

from dataclasses import dataclass
from pathlib import Path
import json

import pandas as pd


@dataclass
class MotionSession:
    metadata: dict
    samples: pd.DataFrame
    context: pd.DataFrame
    events: pd.DataFrame
    mouse: pd.DataFrame
    placements: pd.DataFrame
    visibility: pd.DataFrame
    lyrics: pd.DataFrame


def _load_csv(path: Path) -> pd.DataFrame:
    frame = pd.read_csv(path, keep_default_na=False, na_values=["NaN"])
    # Mouse callbacks have no physics tick ID; timing/sequence are universal.
    for column in ("t_ns", "seq"):
        if column not in frame.columns:
            raise ValueError(f"{path.name} is missing required column {column}")
        frame[column] = pd.to_numeric(frame[column], errors="raise")
    if "tick" in frame.columns:
        frame["tick"] = pd.to_numeric(frame["tick"], errors="raise")
    # Input and render callbacks can enqueue concurrently; preserve globally
    # timestamped events but sort in analysis rather than reject valid files.
    frame = frame.sort_values(["t_ns", "seq"], kind="stable").reset_index(drop=True)
    frame["t_s"] = frame["t_ns"] / 1_000_000_000.0
    return frame


def load_session(directory: str | Path, *, join_context: bool = True,
                 sample_source: str = "all") -> MotionSession:
    """Read metadata + three streams; align context backwards in time.

    sample_source: 'all', 'frame' or 'tick'. Raw and aligned frames can
    be kept separate; do not treat frame samples as additional physics ticks.
    """
    path = Path(directory).expanduser().resolve()
    with (path / "metadata.json").open(encoding="utf-8") as f:
        metadata = json.load(f)
    if metadata.get("schema_version") not in (2, 3):
        raise ValueError("Unsupported motion recorder schema")

    samples = _load_csv(path / "samples.csv")
    context = _load_csv(path / "context.csv")
    events = _load_csv(path / "events.csv")
    mouse = _load_csv(path / "mouse.csv")
    placements = _load_csv(path / "placements.csv") if metadata["schema_version"] >= 3 else pd.DataFrame()
    visibility = _load_csv(path / "visibility.csv") if metadata["schema_version"] >= 3 else pd.DataFrame()
    lyrics = _load_csv(path / "lyrics.csv") if metadata["schema_version"] >= 3 else pd.DataFrame()
    if sample_source != "all":
        if sample_source not in {"frame", "tick"}:
            raise ValueError("sample_source must be all, tick, or frame")
        samples = samples.loc[samples["source"] == sample_source].copy()

    # Stored physics velocity is blocks/tick, not blocks/second.
    for axis in ("x", "y", "z"):
        samples[f"v{axis}_blocks_s"] = samples[f"v{axis}"] * 20
    samples["is_elytra_flight"] = samples["movement_mode"] == "elytra_flight"
    samples["is_creative_flight"] = samples["movement_mode"] == "creative_flight"
    samples["is_vehicle"] = samples["movement_mode"] == "vehicle"

    if join_context and not samples.empty and not context.empty:
        # Context at t is allowed for samples at or after t, never before.
        context_columns = [c for c in context if c not in {"seq", "tick", "t_s"}]
        samples = pd.merge_asof(
            samples.sort_values(["t_ns", "seq"]),
            context[context_columns].sort_values("t_ns"),
            on="t_ns", direction="backward", suffixes=("", "_context")
        )
        samples["t_s"] = samples["t_ns"] / 1e9
    return MotionSession(metadata, samples, context, events, mouse, placements, visibility, lyrics)


if __name__ == "__main__":
    import argparse

    parser = argparse.ArgumentParser(description="Inspect a Spatial Lyrics local recording")
    parser.add_argument("session", help="Session directory containing metadata.json and CSV files")
    args = parser.parse_args()

    loaded = load_session(args.session)
    print(json.dumps(loaded.metadata, indent=2))
    print("Motion samples:", len(loaded.samples))
    print("Environment samples:", len(loaded.context))
    print("Events:", len(loaded.events))
    print("Mouse events:", len(loaded.mouse))
    print("Visibility samples:", len(loaded.visibility))
    print("Observed lyric intervals:", len(loaded.lyrics))
    if not loaded.samples.empty:
        print("Movement regimes:\n", loaded.samples.groupby("movement_mode").size().to_string())
