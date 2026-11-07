import dev.lyricstelescope.OnFootFollow;
public class OnFootFollowTest {
 static void close(double a,double b){if(Math.abs(a-b)>1.e-6)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
  close(OnFootFollow.strength(0,0,true,20,false,true),0);
  close(OnFootFollow.strength(0,1,true,20,false,true),0);
  close(OnFootFollow.strength(0,5.5,true,20,false,true),0.2);
  close(OnFootFollow.strength(0,5.5,true,50,false,true),0.5);
  close(OnFootFollow.strength(0,5.5,false,20,false,true),0);
  close(OnFootFollow.strength(0.7,16,true,20,false,true),0.7);
  close(OnFootFollow.strength(1,30,true,20,false,true),1);
  close(OnFootFollow.strength(0.5,10,true,20,true,true),0);
  close(OnFootFollow.strength(0.5,10,true,20,true,false),0.5);
  close(OnFootFollow.strength(0,5.5,true,100,false,true),0.5);
  close(OnFootFollow.strength(0,Double.NaN,true,20,false,true),0);
  System.out.println("PASS: walking/sprint speed blend, high speed preservation, scope freeze, enabled states, caps");
 }
}
