package test.mix;
import net.minecraft.gametest.framework.GameTestServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(GameTestServer.class)
abstract class Tick {
 @Inject(method="tickServer",at=@At("HEAD"))
 private void runChecks(java.util.function.BooleanSupplier time,CallbackInfo ci){
  try{test.ClientChecks.check();test.Check.run(((GameTestServer)(Object)this).overworld());System.out.println("CHECKS PASSED");System.exit(0);}catch(Throwable t){t.printStackTrace();System.exit(8);}
 }
}
