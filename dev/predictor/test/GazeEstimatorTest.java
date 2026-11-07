package predictor;
public final class GazeEstimatorTest {
 static void yes(boolean b,String message){if(!b)throw new AssertionError(message);}
 public static void main(String[] args){
  GazeEstimator m=new GazeEstimator();
  long t=10_000_000_000L;
  for(int i=0;i<12;i++)m.sample(i*0.015,0.05,t+i*50_000_000L,false);
  var f=m.forecast(t+12*50_000_000L);
  yes(f.yawRadians()>0.165,"Predict forward into ongoing scan");
  yes(f.confidence()>0.3,"Meaningful confidence after repeated samples");
  double maxChange=Math.toRadians(22);
  yes(f.yawRadians()-0.165<maxChange+1e-6,"Bounded prediction");
  m.sample(Math.PI-0.03,0,t+2_000_000_000L,true);
  m.sample(-Math.PI+0.03,0,t+2_050_000_000L,true);
  yes(m.forecast(t+2_100_000_000L).yawRadians()!=0,"Yaw wraps safely");
  m.sample(0.5,0,t+3_000_000_000L,true);
  yes(m.forecast(t+3_000_000_000L).confidence()==0,"Reset on missing interval");
  m.sample(0.6,0,t+3_020_000_000L,false);
  yes(m.forecast(t+3_030_000_000L).confidence()==0,"Reset on mode change");
  System.out.println("PASS: smooth pan, angular bounds, 180deg wrap, timeline lag, scoped mode reset");
 }
}
