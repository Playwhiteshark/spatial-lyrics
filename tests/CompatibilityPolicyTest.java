import dev.lyricstelescope.TelescopeCavePolicy;
import dev.lyricstelescope.TelescopeDepthPolicy;
import dev.lyricstelescope.TelescopeFollowRuntime;
import dev.lyricstelescope.TelescopeElytraPolicy;
import net.minecraft.world.phys.Vec3;

public class CompatibilityPolicyTest {
    static void okay(boolean b, String why) { if(!b) throw new AssertionError(why); }
    static void close(double a,double b){if(Math.abs(a-b)>1.e-9)throw new AssertionError(a+" != "+b);}
    public static void main(String[] args) {
        okay(!TelescopeDepthPolicy.shouldForceDepth(true,true), "upstream see through wins");
        okay(TelescopeDepthPolicy.shouldForceDepth(true,false), "optional depth works");
        okay(!TelescopeDepthPolicy.shouldForceDepth(false,false), "depth is disabled");
        okay(!TelescopeCavePolicy.isSafeDistance(2.5,6), "avoid too-close cave text");
        okay(TelescopeCavePolicy.isSafeDistance(8,6), "valid cave candidate");
        okay(!TelescopeCavePolicy.isSafeDistance(Double.NaN,6), "bad cave distance");
        close(TelescopeCavePolicy.afterOriginalDistanceWrite(42),42);
        okay(TelescopeFollowRuntime.needsIndependentLowSpeed(5.5,true,false,false), "sprint following is independent");
        okay(!TelescopeFollowRuntime.needsIndependentLowSpeed(15,true,false,false), "original high-speed following untouched");
        okay(!TelescopeFollowRuntime.needsIndependentLowSpeed(5.5,true,true,false), "spyglass doesn't use walking following");
        okay(!TelescopeFollowRuntime.needsIndependentLowSpeed(5.5,true,false,true), "elytra doesn't use walking following");
        Vec3 delta=TelescopeElytraPolicy.safeMotion(new Vec3(1,2,3),new Vec3(2,3,4));
        okay(delta!=null,"real movement accepted");close(delta.x,1);close(delta.y,1);close(delta.z,1);
        okay(TelescopeElytraPolicy.safeMotion(new Vec3(0,0,0),new Vec3(200,0,0))==null, "teleport discarded");
        System.out.println("PASS: depth precedence, cave cutoff and distance, running gate, elytra delta safety");
    }
}
