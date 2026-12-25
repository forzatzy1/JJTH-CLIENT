package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.ItemScales;
import net.minecraft.class_1799;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value = class_4603.class, remap = false)
abstract class TotemPop {
   @Shadow(remap = false)
   private class_1799 field_59972;

   @ModifyArgs(
      method = "method_70939(Lnet/minecraft/class_4587;FLnet/minecraft/class_11659;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4587;method_22905(FFF)V", remap = false),
      remap = false,
      require = 0
   )
   private void jjth$smallPop(Args var1) {
      float var2 = ItemScales.pop(this.field_59972);
      if (var2 != 1.0F) {
         for (int var3 = 0; var3 < 3; var3++) {
            var1.set(var3, (Float)var1.get(var3) * var2);
         }
      }
   }
}
