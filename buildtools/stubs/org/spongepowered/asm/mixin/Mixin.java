package org.spongepowered.asm.mixin;
import java.lang.annotation.*;
/** Compile-only stub. Actual Mixin dependency is provided by Fabric Loader. */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface Mixin { String[] targets() default {}; boolean remap() default true; }
