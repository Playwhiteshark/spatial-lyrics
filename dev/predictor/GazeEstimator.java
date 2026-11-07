package predictor;

/**
 * Source-only proof of concept. Not packaged with the mod and never changes lyrics.
 * Data: camera yaw/pitch radians + monotonic timestamp, no world scans or allocations per sample.
 */
public final class GazeEstimator {
    public record Forecast(double yawRadians, double pitchRadians, double confidence, double secondsAhead) {}
    private boolean hasSample, scoped;
    private long lastNanos;
    private double yaw, pitch, yawRate, pitchRate;
    private int count;

    public void reset() {
        hasSample=false; yawRate=pitchRate=0; count=0;
    }
    public void sample(double y, double p, long t, boolean isScoped) {
        if (!Double.isFinite(y) || !Double.isFinite(p)) return;
        if (!hasSample || scoped!=isScoped || t<=lastNanos) {
            scoped=isScoped; yaw=y; pitch=clamp(p,-Math.PI/2,Math.PI/2);
            lastNanos=t; hasSample=true; count=1; yawRate=pitchRate=0; return;
        }
        double delta=(t-lastNanos)*1.e-9;
        if (delta<0.012) return;
        if (delta>0.25) { reset(); sample(y,p,t,isScoped); return; }
        double angularYaw=wrap(y-yaw);
        double angularPitch=p-pitch;
        // Sudden jerks, dimension changes, teleports and lost samples should not be extrapolated.
        if (Math.abs(angularYaw)>1.0 || Math.abs(angularPitch)>0.7) {
            reset(); sample(y,p,t,isScoped); return;
        }
        double maxRate=isScoped ? 3.0 : 6.0;
        double alpha=isScoped ? 0.24 : 0.36;
        yawRate += alpha*(clamp(angularYaw/delta,-maxRate,maxRate)-yawRate);
        pitchRate += alpha*(clamp(angularPitch/delta,-maxRate,maxRate)-pitchRate);
        yaw=y; pitch=clamp(p,-Math.PI/2,Math.PI/2); lastNanos=t;
        count=Math.min(1000,count+1);
    }
    public Forecast forecast(long lyricStartNanos) {
        if (!hasSample) return new Forecast(0,0,0,0);
        double duration=clamp((lyricStartNanos-lastNanos)*1.e-9,0,scoped?0.4:0.25);
        double maxAngle=scoped?Math.toRadians(12):Math.toRadians(22);
        double changeYaw=clamp(yawRate*duration,-maxAngle,maxAngle);
        double changePitch=clamp(pitchRate*duration,-maxAngle,maxAngle);
        // Require multiple samples. Slow, stable pans are more predictable than single-frame jerks.
        double sampleConfidence=clamp((count-1)/8.0,0,1);
        double driftConfidence=1.0-duration/(scoped?0.8:0.5);
        return new Forecast(wrap(yaw+changeYaw), clamp(pitch+changePitch,-Math.PI/2,Math.PI/2),
                            clamp(sampleConfidence*driftConfidence,0,1), duration);
    }
    private static double wrap(double x) { return Math.atan2(Math.sin(x),Math.cos(x)); }
    private static double clamp(double v,double a,double b){return Math.max(a,Math.min(b,v));}
}
