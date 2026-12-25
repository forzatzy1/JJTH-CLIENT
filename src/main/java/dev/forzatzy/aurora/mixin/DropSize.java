package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.ItemScales;
import net.minecraft.class_10039;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1542;
import net.minecraft.class_4587;
import net.minecraft.class_916;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_916.class, remap = false)
abstract class DropSize {
   @Inject(method = "method_62470(Lnet/minecraft/class_1542;Lnet/minecraft/class_10039;F)V", at = @At("RETURN"), remap = false)
   private void jjth$rememberDrop(class_1542 var1, class_10039 var2, float var3, CallbackInfo var4) {
      ItemScales.tag(var2, var1.method_6983());
   }

   @Inject(
      method = "method_3996(Lnet/minecraft/class_10039;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V",
      at = @At("HEAD"),
      remap = false
   )
   private void jjth$drop(class_10039 var1, class_4587 var2, class_11659 var3, class_12075 var4, CallbackInfo var5) {
      ItemScales.push(var2, ItemScales.drop(var1));
   }

   @Inject(
      method = "method_3996(Lnet/minecraft/class_10039;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V",
      at = @At("RETURN"),
      remap = false
   )
   private void jjth$endDrop(class_10039 var1, class_4587 var2, class_11659 var3, class_12075 var4, CallbackInfo var5) {
      var2.method_22909();
   }
}
