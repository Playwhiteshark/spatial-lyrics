package com.showthelyrics.gui.controls;
import java.util.function.DoubleFunction;
public class SliderRow extends Row {
  public final Field<Double> field;
  public SliderRow(String key,Field<Double> f,double min,double max,double step,DoubleFunction<String> fmt){super(key);field=f;}
}
