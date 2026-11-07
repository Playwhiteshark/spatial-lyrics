package com.showthelyrics.gui;
import java.util.List;
import com.showthelyrics.gui.controls.Row;
public final class MenuPages {
  public record Page(String id, String[] icon, List<Row> rows) { }
}
