package com.showthelyrics.media;
public final class TrackInfo {
    private final long duration, position;
    public TrackInfo(String title, String artist, String album, long durationMs, long positionMs,
                     boolean playing, byte[] artBytes, String artUrl, long sampledAtMs) {
        duration=durationMs;position=positionMs;
    }
    public static String keyOf(String artist, String title) { return (artist+"|"+title).toLowerCase(); }
    public long getPositionMs() { return position; }
    public long getDurationMs() { return duration; }
}
