"""Retrospective *geometric* placement evaluation, not attention tracking.

This script compares the rendered lyric anchor with four NEVER-RENDERED
alternatives, using the camera movement that actually occurred afterwards.
Only a research label: it is not evidence that the player read any words.
Do not use future visibility scores as model input features.

Usage:
    python -m analysis.placement_report path/to/recording
    # or
    from analysis.placement_report import score_placements
    df = score_placements(session)
"""
from __future__ import annotations

from pathlib import Path
import pandas as pd

from .load_motion import MotionSession, load_session


def score_placements(session: MotionSession) -> pd.DataFrame:
    columns = [
        "line_id", "candidate_id", "kind", "center_in_fov_seconds_est",
        "center_with_clear_collision_ray_seconds_est", "first_center_s",
        "closest_camera_distance_blocks", "frustum_measurement_fraction",
        "clear_ray_fraction_on_tested_samples", "samples",
    ]
    if session.visibility.empty:
        return pd.DataFrame(columns=columns)

    data = session.visibility.sort_values(["line_id", "candidate_id", "t_ns", "seq"])
    records = []
    for (line_id, candidate), raw in data.groupby(["line_id", "candidate_id"], sort=False):
        a = raw.sort_values(["t_ns", "seq"]).reset_index(drop=True).copy()
        t = pd.to_numeric(a["t_ns"], errors="coerce") / 1e9
        t0 = t.shift(1)
        dt = (t - t0).clip(lower=0, upper=0.25).fillna(0)
        center = a["center_in_frustum"].eq(1)
        valid = a["fov_valid"].eq(1)
        visible_span = center & center.shift(1, fill_value=False)
        center_seconds = float(dt[visible_span].sum())

        tested = ~a["ray_status"].eq("not_sampled")
        known = a["ray_status"].where(tested).ffill()
        last_test_time = t.where(tested).ffill()
        fresh_clear = known.eq("clear") & (t - last_test_time).le(0.5)
        clear_seconds = float(dt[visible_span & fresh_clear].sum())

        first_center = a.loc[center, "elapsed_ns"]
        first_s = (float(first_center.min()) / 1e9) if not first_center.empty else float("nan")
        valid_distance = pd.to_numeric(a["distance"], errors="coerce").dropna()
        kind = "actual_rendered" if candidate == "actual_rendered" else (
            "actual_physical_unrendered" if candidate == "actual_physical"
            else "hypothetical_unrendered"
        )
        actually_tested = a.loc[tested, "ray_status"]
        records.append({
            "line_id": line_id,
            "candidate_id": candidate,
            "kind": kind,
            "center_in_fov_seconds_est": center_seconds,
            "center_with_clear_collision_ray_seconds_est": clear_seconds,
            "first_center_s": first_s,
            "closest_camera_distance_blocks": (
                float(valid_distance.min()) if len(valid_distance) else float("nan")
            ),
            "frustum_measurement_fraction": float(valid.mean()),
            "clear_ray_fraction_on_tested_samples": (
                float(actually_tested.eq("clear").mean()) if len(actually_tested)
                else float("nan")
            ),
            "samples": len(a),
        })
    return pd.DataFrame.from_records(records, columns=columns)


def compare_to_alternatives(session: MotionSession) -> pd.DataFrame:
    """One row per line: actual compared to best *hypothetical* future encounter.

    This is hindsight evaluation only. Unrendered alternatives do not simulate
    text size, alpha, glyph box, occlusion by shaders or spyglass circular mask.
    """
    report = score_placements(session)
    if report.empty:
        return pd.DataFrame()
    eligible = report.loc[
        report["candidate_id"].eq("actual_rendered")
        | report["candidate_id"].str.startswith("shadow_")
    ]
    # If effective FOV or a genuine LOS test is absent, avoid publishing a
    # misleading "best" placement with all scores simply set to zero.
    eligible = eligible.loc[eligible["frustum_measurement_fraction"] > 0]
    known_rays = session.visibility.groupby(["line_id", "candidate_id"])["ray_status"].apply(
        lambda s: s.isin(["clear", "blocked_collision", "blocked_in_near_prefix"]).any()
    )
    eligible = eligible.loc[eligible.apply(
        lambda row: bool(known_rays.get((row["line_id"], row["candidate_id"]), False)),
        axis=1
    )]
    if eligible.empty:
        return pd.DataFrame()
    best_idx = eligible.groupby("line_id")[
        "center_with_clear_collision_ray_seconds_est"
    ].idxmax()
    selected = eligible.loc[best_idx, [
        "line_id", "candidate_id",
        "center_with_clear_collision_ray_seconds_est"
    ]].rename(columns={
        "candidate_id": "best_geometric_candidate",
        "center_with_clear_collision_ray_seconds_est": "best_clear_s_est"
    })
    actual = eligible.loc[eligible["candidate_id"].eq("actual_rendered"), [
        "line_id", "center_with_clear_collision_ray_seconds_est"
    ]].rename(columns={
        "center_with_clear_collision_ray_seconds_est": "actual_clear_s_est"
    })
    out = selected.merge(actual, how="inner", on="line_id")
    out["hypothetical_gain_s_est"] = (
        out["best_clear_s_est"] - out["actual_clear_s_est"]
    )
    return out


if __name__ == "__main__":
    import argparse
    parser = argparse.ArgumentParser()
    parser.add_argument("session", type=Path)
    args = parser.parse_args()
    loaded = load_session(args.session)
    report = score_placements(loaded)
    print(report.to_string(index=False))
    comparison = compare_to_alternatives(loaded)
    print("\nActual versus best hindsight candidate (proxy, NOT proven readability):")
    print(comparison.to_string(index=False))
