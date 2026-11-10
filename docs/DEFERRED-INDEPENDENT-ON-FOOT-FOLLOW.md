# Deferred experiment: independent on-foot follow cap

**Status: DOCUMENTED ONLY — NOT ACTIVE in Spatial Lyrics v0.1.18.**
Date: 10 November 2026.

## The two possible semantics

The shipped, user-approved design is:

```text
effective normal on-foot follow
  = min(1, original Anchor Follow) × on-foot intensity/100 × speedActivation
```

At a saved original Anchor Follow of 80%, the new on-foot slider at 100% produces **up to 80%** camera-translation following. At 50%, it produces up to 40%. The original slider retains absolute authority for all modes.

A **future, explicitly optional independent-cap mode** could instead define:

```text
effective normal on-foot follow
  = independentOnFootCap/100 × on-foot intensity/100 × speedActivation
```

It would allow, e.g., 100% on-foot following when original Anchor Follow remains at 80%. **This is NOT wanted as the current default or the current user-approved behaviour.** Distinguish the independent *cap* from the activation *intensity*: they're different dimensions, and introducing both may clutter the original Advanced page.

## How the experimental version was implemented (then withdrawn)

The original **Show the Lyrics 2.0.2+26.3** renderer `com.showthelyrics.render.Lyrics3DRenderer.render(LevelRenderContext)` executes the whole anchor translation in its own code:

```java
if (lastCameraPos != null && config.anchorFollow3D > 0) {
    double follow = Math.min(1, config.anchorFollow3D) * followStrength();
    if (follow > 0) worldAnchor = worldAnchor.add(camera.pos().subtract(lastCameraPos).scale(follow));
}
```

This is derived from the pinned original JAR's `javap -c -p` bytecode and should be reverified if the upstream dependency changes. It reads `config.anchorFollow3D` **twice**: once for the guard and once for the multiplier. Patching just `followStrength()` cannot exceed that master cap. No separate lyric rendering/movement controller is needed.

The briefly prototyped, **since-reverted** Mixin on branch `feat/on-foot-full-follow-intensity-20261110`, commit `4172a9be81e59c04574112b11c3ed2415646a2ae`, intercepted both reads using:

```java
@Redirect(
    method = "render",
    at = @At(
        value = "FIELD",
        target = "Lcom/showthelyrics/config/LyricsConfig;anchorFollow3D:D",
        opcode = Opcodes.GETFIELD
    ),
    require = 2,
    remap = false
)
private static double spatial$effectiveOnFootFollowCap(LyricsConfig config) {
    return spatial$onFootFollowActive()
        ? /* independently configured on-foot cap, e.g. 1.0 */
        : config.anchorFollow3D;
}
```

The second piece was the existing targeted `@Inject(method="followStrength", at=@At("RETURN"), cancellable=true, remap=false)`, which on-foot returns the configured speed/intensity activation fraction. The original renderer then multiplies the two and moves `worldAnchor` itself by the real camera translation, with no new anchor generation.

The prototype used a fixed on-foot cap of 1.0 and bypassed the original master only on foot. It was *withdrawn* after the user clarified that **100% intensity should mean 100% of the original Anchor Follow maximum**. The production v0.1.18 Mixin therefore **contains NO `@Redirect`** and does not alter `LyricsConfig.anchorFollow3D` in memory or on disk.

## Safeguards if the independent-cap experiment is requested later

- New feature must be **opt-in**, off by default, clearly labelled *"Independent on-foot follow maximum"* rather than conflating it with the intensity or the original master slider.
- Apply the override only to **normal, unscoped, on-foot** movement: `player != null && !player.isScoping() && !player.isFallFlying() && !player.isPassenger()`. Never affect **elytra** at any speed (scoped/unscoped), riding, scoped spyglass, or upstream `anchorFollow3D` config persistence.
- Intercept **both** original `render` field reads (guard and multiplier), not only the multiplier; require exact match count and bytecode verification, with care about conflicts with other Mixins that target the same field. If the original JAR changes, re-disassemble and adjust injection site. Consider a narrower compatible accessor strategy if a MixinExtras-compatible injector is available; do not add unnecessary libraries.
- The upstream original renderer remains solely responsible for `worldAnchor += cameraDelta * effectiveFollow`. No extra per-frame anchor movement, teleporting, screen-lock rotation, blending, or lyric recreation.
- Preserve the currently shipped master-capped behaviour as default, give a genuine off switch, and test (a) master 0%, 35%, 80%, 100%, (b) independent on-foot cap 0%, 50%, 100%, (c) walking/sprint-jumping changes and (d) both elytra modes unchanged.
- Do not implement without user approval. This is **not part of predictive lyric placement** or compact normal-flight placement.

## Current production implementation

In v0.1.18, `NormalMovementFollow.effectiveFollow(speed,start,intensityPercent)` computes only an activation multiplier from 0 to 1. The upstream original renderer still multiplies by its saved `anchorFollow3D`, so 100% intensity respects the user's 80% master. See `src/main/java/dev/lyricstelescope/mixin/LyricsRendererMixin.java`.
