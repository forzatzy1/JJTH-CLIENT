package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.ShieldOwners;
import net.minecraft.class_10426;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_989;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_989.class, remap = false)
abstract class WornShield {
   @Inject(
      method = "method_17162(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10426;FF)V",
      at = @At("HEAD"),
      remap = false,
      require = 0
   )
   private void jjth$wearHEAD(class_4587 var1, class_11659 var2, int var3, class_10426 var4, float var5, float var6, CallbackInfo var7) {
      ShieldOwners.start(ShieldOwners.wearer(var4));
   }

   @Inject(
      method = "method_17162(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10426;FF)V",
      at = @At("RETURN"),
      remap = false,
      require = 0
   )
   private void jjth$wearRETURN(class_4587 var1, class_11659 var2, int var3, class_10426 var4, float var5, float var6, CallbackInfo var7) {
      ShieldOwners.end();
   }
}
