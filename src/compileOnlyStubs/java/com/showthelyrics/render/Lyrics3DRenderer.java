package com.showthelyrics.render;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Compile-only ABI for the original renderer's package-private CameraView
 * record. The upstream compiled class is used in Minecraft. This placeholder
 * is in a separate source set and NEVER included in the released mod JAR.
 */
public final class Lyrics3DRenderer {
    private Lyrics3DRenderer() {}
    public record CameraView(Vec3 pos, Quaternionf orientation) {}
}
