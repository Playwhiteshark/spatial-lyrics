# Ready-to-use motion and lyric placement data

Install `pandas` once: `python -m pip install pandas`.

```python
from analysis.load_motion import load_session
from analysis.placement_report import score_placements, compare_to_alternatives

session = load_session("config/spatial-lyrics-motion/<recording folder>")

glides = session.samples.query("movement_mode == 'elytra_flight'")
print(session.metadata["initial_gamemode"])
print(session.lyrics[["line_id", "began_ns", "ended_ns", "center_in_frustum_ms"]])

geometry = score_placements(session)
hindsight = compare_to_alternatives(session)
print(geometry.head())
print(hindsight.head())
```

`center_in_frustum_ms` is **estimated anchor-center FOV exposure**, NOT proof of full text readability or human attention. The counterfactual alternatives are frozen but **not rendered**. They supply geometric hindsight labels for comparing anchor policies.

All streams use session-relative monotonic timestamps and session-relative spatial coordinates. Player velocity in `samples.csv` is originally blocks/tick; the loader supplies convenience blocks/second columns. Context is merged only from previous observed timestamps, so future terrain samples are not leaked into past samples. Events and SDL3 mouse inputs retain their own event timestamps.

Important: seven CSV streams (`samples`, `context`, `events`, `mouse`, `placements`, `visibility`, `lyrics`) plus `metadata.json` are local-only. Review files before sharing; raw world/server IDs and lyric text are not captured. See `docs/PLACEMENT-MEASUREMENTS.md` for limitations and detailed geometry/raycast semantics.
