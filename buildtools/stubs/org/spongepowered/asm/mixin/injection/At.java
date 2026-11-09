package org.spongepowered.asm.mixin.injection;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
public @interface At {
    enum Shift { NONE, BEFORE, AFTER, BY }
    String value();
    String target() default "";
    int opcode() default -1;
    Shift shift() default Shift.NONE;
}
