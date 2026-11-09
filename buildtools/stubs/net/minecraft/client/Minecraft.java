package net.minecraft.client;
public final class Minecraft {
    public Object level;
    private static final Minecraft CLIENT = new Minecraft();
    public static Minecraft getInstance() { return CLIENT; }
}
