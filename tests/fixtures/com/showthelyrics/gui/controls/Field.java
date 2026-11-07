package com.showthelyrics.gui.controls;
import java.util.function.*;
public record Field<T>(Function<Object,T> getter, BiConsumer<Object,T> setter) {
  public static <T> Field<T> of(Function<Object,T> getter, BiConsumer<Object,T> setter) { return new Field<>(getter,setter); }
  public T get() {return getter.apply(null);}
  public void set(T v) {setter.accept(null,v);}
}
