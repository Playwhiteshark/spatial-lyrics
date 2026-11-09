package net.minecraft.world.phys;
/** Compile-only stub; never packaged in the add-on. */
public class Vec3 {
    public final double x, y, z;
    public Vec3(double x, double y, double z) { this.x=x; this.y=y; this.z=z; }
    public Vec3 add(Vec3 o) { return new Vec3(x+o.x, y+o.y, z+o.z); }
}
