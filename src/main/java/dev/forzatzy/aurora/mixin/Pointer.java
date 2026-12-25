package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.Hud;
import dev.forzatzy.aurora.PauseCard;
import net.minecraft.class_1041;
import net.minecraft.class_11910;
import net.minecraft.class_310;
import net.minecraft.class_312;
import net.minecraft.class_433;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_312.class)
abstract class Pointer {
   @Inject(method = "method_1601", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
   private void jjth$logo(long var1, class_11910 var3, int var4, CallbackInfo var5) {
      Hud.click(var3.comp_4801(), var4);
      if (var4 == 1 && var3.comp_4801() == 0) {
         class_310 var6 = class_310.method_1551();
         if (var6.field_1755 instanceof class_433 var7 && var7.method_53558() && var6.method_18506() == null) {
            class_1041 var9 = var6.method_22683();
            if (var9.method_4490() == var1 && PauseCard.click(var7, var6.field_1729.method_68879(var9), var6.field_1729.method_68883(var9))) {
               var5.cancel();
            }
         }
      }
   }
}
