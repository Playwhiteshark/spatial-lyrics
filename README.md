# Spatial Lyrics

A client-side Fabric add-on for the Minecraft mod **Show the Lyrics**. It places synced lyrics out in the world, so you can read them through a spyglass and while flying with an elytra.

> **Work in progress.** Version 0.1.24. The Minecraft 26.4.1 update passes its automated checks, but hasn't been played in-game yet. More features are planned, and settings may change between versions.

## What it does

- **Spyglass lyrics:** while you scope, each line is anchored in the sky or near the terrain you're looking at, at a readable size.
- **Varied positions:** successive lines appear in different places around the view. Set variety to 0% to keep them centred.
- **Elytra flight:** each new scoped line is either fixed in the world or follows you, chosen from your speed and its distance. You can also pick one mode yourself.
- **Follow on foot:** lyrics can start following you at a lower speed, up to the limit set in Show the Lyrics.
- **No mid-line jumps:** a line finishes in the view it started in when you raise or lower the spyglass.
- **Test Lab:** preview placement in-game with sample lines, without playing music.

### Experimental, off by default

- **Shadow-free lyrics:** stops Complementary Unbound from shading the lyric text. It hasn't been confirmed in-game yet. It makes a modified copy of the shaderpack you already have, on your computer, and leaves the original file alone. Check your pack's licence first, and don't share the modified copy.
- **Motion recording:** saves movement and lyric placement data to local files for tuning. It doesn't upload anything or save lyrics or track names.

## Requirements

- Minecraft 26.4.1
- Fabric Loader 0.20.1 or newer, and Fabric API
- Show the Lyrics 2.2.4+26.4.1 for Fabric, installed separately
- For shadow-free lyrics only: Iris for 26.4.1 and Complementary Unbound

## Install

There are no packaged releases yet, so build the jar first. Put it in your `mods` folder next to Show the Lyrics, and keep only one version of Spatial Lyrics there. The settings are in **Show the Lyrics → Position**.

For Minecraft 26.3 with Show the Lyrics 2.0.2, build version 0.1.23 from commit `1cde272`.

## Build

You need JDK 25 and Gradle 9.9.0.

```bash
gradle clean build
```

The jar is written to `build/libs`. Use the one without `-sources` in its name. See [build and source](docs/BUILD-AND-SOURCE.md) for details.

## More

- [Architecture](docs/ARCHITECTURE.md)
- [Version history](docs/VERSION-HISTORY.md)
- [Test plan](tests/TEST_PLAN.md)
- [Predictive placement design](docs/PREDICTIVE-PLACEMENT-DESIGN.md) (not built yet)
- [Development log](docs/DEVELOPMENT-LOG.md)

## Licence

Spatial Lyrics is under the [MIT licence](LICENSE). That covers this add-on only. Show the Lyrics is All Rights Reserved, and Complementary has its own licence. Neither is included here, and this project isn't affiliated with either author.
