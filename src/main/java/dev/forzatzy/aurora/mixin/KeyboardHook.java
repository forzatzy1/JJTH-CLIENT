package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.Inputs;
import net.minecraft.class_11908;
import net.minecraft.class_309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_309.class)
abstract class KeyboardHook {
   @Inject(method = "method_1466", at = @At("HEAD"), cancellable = true, remap = false)
   private void aurora$open(long var1, int var3, class_11908 var4, CallbackInfo var5) {
      Inputs.open(var1, var3, var4, var5);
   }
}
