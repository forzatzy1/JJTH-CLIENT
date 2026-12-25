package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.Aurora;
import net.minecraft.class_10055;
import net.minecraft.class_591;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_591.class)
abstract class PoseHook {
   @Inject(method = "method_62110(Lnet/minecraft/class_10055;)V", at = @At("TAIL"), remap = false)
   private void aurora$pose(class_10055 var1, CallbackInfo var2) {
      Aurora.pose((class_591)(Object)this, var1);
   }
}
