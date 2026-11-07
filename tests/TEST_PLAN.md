# In-game validation plan (not completed)

Use the exact Minecraft Java 26.3 / Fabric Loader 0.19.5 / Show the Lyrics 2.0.2+26.3 installation.

1. Back up the mod profile and remove previous v0.1.0 add-on JAR. Install 0.1.1 only.
2. Start the game with Sodium, Iris, Complementary and Distant Horizons as before. If it fails, save the complete last Caused by and latest.log.
3. Open Show the Lyrics settings, Advanced, scroll to bottom. Confirm all four switches, sliders, and Reset button are visible, accurately named, clickable, save after leaving/reentering, and do not change original options.
4. Turn **Spyglass world lyrics OFF**, verify regular Show the Lyrics functions as before.
5. Turn it ON, view an animated song line through the spyglass, rotate, strafe, move forward, change tracks, leave/reenter a world. Measure stability of anchor and actual spatial scaling.
6. In SCATTER layout, toggle single-line ON/OFF while scoping and ensure original layout restored after scoping.
7. Test depth ON/OFF with a mob walking across the words, then compare blocks and terrain. Test both shader ON and OFF. Record when entities do not occlude text.
8. Cave feature OFF baseline, then ON near a wall, tunnel and open cave. Watch FPS and text visibility. Ensure turning OFF restores baseline.
9. Test unusual sequences: world unload, dimensional travel, sprint/elytra, music pause, GUI close, change of song during scope.
10. Remove add-on and confirm Show the Lyrics returns to baseline with unchanged upstream configuration.

## Additional v0.1.2 tests

- Raise and lower spyglass during the *same normal lyric*: it stays normal.
- Lower and raise during a telescope lyric: it stays telescope-style, including cached proxy on lowering.
- Next lyric uses whichever presentation is selected at its own beginning.
- Test multiple visible lines, prior-line scatter effects and dimension changes.

## Additional v0.1.3 tests

- Normal lyric at slow walk, sprint and elytra speed with follow ON/OFF; test slider 0%, 20%, 50%.
- Upstream Anchor Follow at 0%, 50%, 100%; this remains the master multiplier.
- Telescope line with stationary setting enabled/disabled and while player runs.
- Check new settings presence without Mod Menu and restored after restarting.
- Predictor is currently a source-only prototype and should have NO in-game effect.
