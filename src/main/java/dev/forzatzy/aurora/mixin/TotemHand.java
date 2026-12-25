package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.ItemScales;
import net.minecraft.class_11659;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_759;
import net.minecraft.class_811;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_759.class, remap = false)
abstract class TotemHand {
   @Inject(
      method = "method_3233(Lnet/minecraft/class_1309;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V",
      at = @At("HEAD"),
      remap = false
   )
   private void jjth$hand(class_1309 var1, class_1799 var2, class_811 var3, class_4587 var4, class_11659 var5, int var6, CallbackInfo var7) {
      ItemScales.push(var4, ItemScales.hand(var2));
   }

   @Inject(
      method = "method_3233(Lnet/minecraft/class_1309;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V",
      at = @At("RETURN"),
      remap = false
   )
   private void jjth$endHand(class_1309 var1, class_1799 var2, class_811 var3, class_4587 var4, class_11659 var5, int var6, CallbackInfo var7) {
      var4.method_22909();
   }
}
