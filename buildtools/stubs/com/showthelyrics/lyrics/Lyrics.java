package com.showthelyrics.lyrics;
import java.util.List;
public final class Lyrics {
    private final String key;
    private final List<LyricLine> lines;
    private Lyrics(String k,List<LyricLine> l){key=k;lines=List.copyOf(l);}
    public static Lyrics of(String k,List<LyricLine> lines) {return new Lyrics(k,lines);}
    public List<LyricLine> lines() {return lines;}
    public String trackKey() {return key;}
}
