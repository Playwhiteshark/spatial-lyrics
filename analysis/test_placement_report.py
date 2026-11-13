"""Smoke-test schema 3 parsing and hindsight proxy scoring with controlled data."""
import csv
import json
import tempfile
import unittest
from pathlib import Path

from analysis.load_motion import load_session
from analysis.placement_report import score_placements, compare_to_alternatives


def write_table(directory, name, headers, rows):
    with (directory / name).open("w", newline="", encoding="utf-8") as file:
        writer = csv.writer(file)
        writer.writerow(headers)
        writer.writerows(rows)


class PlacementReportTest(unittest.TestCase):
    def test_parser_and_hindsight_comparison(self):
        with tempfile.TemporaryDirectory() as tmp:
            p = Path(tmp)
            (p / "metadata.json").write_text(json.dumps({"schema_version": 3}), encoding="utf-8")
            write_table(p, "samples.csv",
                        ["t_ns", "seq", "tick", "source", "vx", "vy", "vz", "movement_mode"],
                        [[0, 1, 0, "frame", 0, 0, 0, "grounded"],
                         [300000000, 9, 6, "frame", 0, 0, 0, "elytra_flight"]])
            write_table(p, "context.csv", ["t_ns", "seq", "tick", "biome"],
                        [[0, 2, 0, "minecraft:plains"]])
            write_table(p, "events.csv", ["t_ns", "seq", "tick", "event", "value"],
                        [[0, 3, 0, "start", "schema_v3"]])
            write_table(p, "mouse.csv", ["t_ns", "seq", "kind", "dx", "dy", "grabbed"],
                        [[0, 4, "move", 1, 0, 1]])
            write_table(p, "placements.csv", [
                "t_ns", "seq", "tick", "line_id", "candidate_id",
                "anchor_x", "anchor_y", "anchor_z"
            ], [[0, 5, 0, 1, "actual", 0, 0, -20]])
            header = [
                "t_ns", "seq", "tick", "line_id", "candidate_id", "elapsed_ns",
                "center_in_frustum", "ray_status", "fov_valid", "distance"
            ]
            rows = [
                [0, 10, 0, 1, "actual_rendered", 0, 1, "clear", 1, 20],
                [100000000, 11, 2, 1, "actual_rendered", 100000000, 1, "not_sampled", 1, 19],
                [200000000, 12, 4, 1, "actual_rendered", 200000000, 0, "not_sampled", 1, 19],
                [0, 13, 0, 1, "shadow_0", 0, 0, "clear", 1, 20],
                [100000000, 14, 2, 1, "shadow_0", 100000000, 1, "not_sampled", 1, 19],
                [200000000, 15, 4, 1, "shadow_0", 200000000, 1, "not_sampled", 1, 18],
                [300000000, 16, 6, 1, "shadow_0", 300000000, 1, "clear", 1, 17],
            ]
            write_table(p, "visibility.csv", header, rows)
            write_table(p, "lyrics.csv", [
                "t_ns", "seq", "tick", "line_id", "began_ns", "ended_ns", "center_in_frustum_ms"
            ], [[300000000, 17, 6, 1, 0, 300000000, 100]])

            session = load_session(p)
            self.assertEqual(len(session.visibility), 7)
            self.assertEqual(len(session.lyrics), 1)
            self.assertEqual(session.samples.iloc[1].vx_blocks_s, 0)
            self.assertEqual(session.samples.iloc[0].biome, "minecraft:plains")
            scored = score_placements(session)
            actual = scored.loc[scored.candidate_id.eq("actual_rendered")].iloc[0]
            shadow = scored.loc[scored.candidate_id.eq("shadow_0")].iloc[0]
            self.assertAlmostEqual(actual.center_in_fov_seconds_est, .1)
            self.assertAlmostEqual(shadow.center_in_fov_seconds_est, .2)
            result = compare_to_alternatives(session).iloc[0]
            self.assertEqual(result.best_geometric_candidate, "shadow_0")
            self.assertGreater(result.hypothetical_gain_s_est, 0)


if __name__ == "__main__":
    unittest.main()
