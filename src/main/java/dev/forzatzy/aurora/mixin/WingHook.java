package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.Dragon;
import net.minecraft.class_10034;
import net.minecraft.class_10055;
import net.minecraft.class_2960;
import net.minecraft.class_979;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_979.class)
abstract class WingHook {
   @Inject(method = "method_64084", at = @At("HEAD"), remap = false, cancellable = true, require = 0)
   private static void jjth$wings(class_10034 var0, CallbackInfoReturnable<class_2960> var1) {
      if (var0 instanceof class_10055 var2) {
         class_2960 var3 = Dragon.flight(var2);
         if (var3 != null) {
            var1.setReturnValue(var3);
         }
      }
   }
}
