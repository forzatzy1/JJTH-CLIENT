package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.Wings;
import net.minecraft.class_10034;
import net.minecraft.class_563;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_563.class)
abstract class SlimWings {
   @Shadow(remap = false)
   @Final
   private class_630 field_3365;
   @Shadow(remap = false)
   @Final
   private class_630 field_27412;

   @Inject(method = "method_17079(Lnet/minecraft/class_10034;)V", at = @At("TAIL"), remap = false, require = 0)
   private void jjth$align(class_10034 var1, CallbackInfo var2) {
      Wings.align(var1, ((class_563)(Object)this).method_63512(), this.field_3365, this.field_27412);
   }
}
