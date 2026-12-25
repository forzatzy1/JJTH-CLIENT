package dev.jjth.motion.mixin;

import dev.jjth.motion.Props;
import net.minecraft.class_1007;
import net.minecraft.class_591;
import net.minecraft.class_922;
import net.minecraft.class_5617.class_5618;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_1007.class, remap = false)
abstract class PropHook extends class_922 {
   private PropHook(class_5618 var1, class_591 var2, float var3) {
      super(var1, var2, var3);
   }

   @Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 1)
   private void jjm$attach(class_5618 var1, boolean var2, CallbackInfo var3) {
      this.method_4046(new Props(this));
   }
}
