package com.showthelyrics.lyrics;
public final class LyricLine {
    private final long startMs, endMs;
    private final String text;
    public LyricLine(long start, long end, String lyric) {startMs=start;endMs=end;text=lyric;}
    public long startMs() {return startMs;}
    public long endMs() {return endMs;}
    public String text() {return text;}
}
