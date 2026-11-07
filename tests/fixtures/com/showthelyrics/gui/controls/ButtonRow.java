package com.showthelyrics.gui.controls;
import java.util.function.*;
public class ButtonRow extends Row {
  public final Runnable action;
  public ButtonRow(String key,Supplier<String> text,Supplier<String> button,BooleanSupplier enabled,Runnable action){super(key);this.action=action;}
}
