package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.GearLayer;
import net.minecraft.class_10055;
import net.minecraft.class_1007;
import net.minecraft.class_11890;
import net.minecraft.class_591;
import net.minecraft.class_922;
import net.minecraft.class_5617.class_5618;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1007.class)
abstract class LayerHook extends class_922<class_11890, class_10055, class_591> {
   private LayerHook(class_5618 var1, class_591 var2, float var3) {
      super(var1, var2, var3);
   }

   @Inject(method = "<init>", at = @At("RETURN"), remap = false)
   private void aurora$layer(class_5618 var1, boolean var2, CallbackInfo var3) {
      this.method_4046(new GearLayer(this));
   }
}
