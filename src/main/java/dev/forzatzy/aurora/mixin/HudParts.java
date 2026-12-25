package dev.forzatzy.aurora.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.forzatzy.aurora.Hud;
import net.minecraft.class_1297;
import net.minecraft.class_2960;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = class_329.class, remap = false)
abstract class HudParts {
   @WrapOperation(
      method = "method_1736",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V",
         ordinal = 0
      ),
      require = 0
   )
   private void jjth$cross(class_332 var1, RenderPipeline var2, class_2960 var3, int var4, int var5, int var6, int var7, Operation<Void> var8) {
      int var9 = Hud.begin(0, var1);
      if (var9 != 0) {
         try {
            var8.call(new Object[]{var1, var2, var3, var4, var5, var6, var7});
         } finally {
            Hud.end(var9, var1);
         }
      }
   }

   @WrapOperation(
      method = "method_1736",
      at = {
            @At(
               value = "INVOKE",
               target = "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V",
               ordinal = 1
            ),
            @At(
               value = "INVOKE",
               target = "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V",
               ordinal = 2
            )
      },
      require = 0
   )
   private void jjth$attack(class_332 var1, RenderPipeline var2, class_2960 var3, int var4, int var5, int var6, int var7, Operation<Void> var8) {
      int var9 = Hud.begin(1, var1);
      if (var9 != 0) {
         try {
            var8.call(new Object[]{var1, var2, var3, var4, var5, var6, var7});
         } finally {
            Hud.end(var9, var1);
         }
      }
   }

   @WrapOperation(
      method = "method_1736",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_332;method_70846(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIIIIIII)V"
      ),
      require = 0
   )
   private void jjth$bar(
      class_332 var1,
      RenderPipeline var2,
      class_2960 var3,
      int var4,
      int var5,
      int var6,
      int var7,
      int var8,
      int var9,
      int var10,
      int var11,
      Operation<Void> var12
   ) {
      int var13 = Hud.begin(1, var1);
      if (var13 != 0) {
         try {
            var12.call(new Object[]{var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11});
         } finally {
            Hud.end(var13, var1);
         }
      }
   }

   @WrapMethod(method = "method_1765", require = 0)
   private void jjth$effects(class_332 var1, class_9779 var2, Operation<Void> var3) {
      int var4 = Hud.begin(2, var1);
      if (var4 != 0) {
         try {
            var3.call(new Object[]{var1, var2});
         } finally {
            Hud.end(var4, var1);
         }
      }
   }

   @WrapMethod(method = "method_55803", require = 0)
   private void jjth$score(class_332 var1, class_9779 var2, Operation<Void> var3) {
      int var4 = Hud.begin(3, var1);
      if (var4 != 0) {
         try {
            var3.call(new Object[]{var1, var2});
         } finally {
            Hud.end(var4, var1);
         }
      }
   }

   @WrapMethod(method = "method_55800", require = 0)
   private void jjth$action(class_332 var1, class_9779 var2, Operation<Void> var3) {
      int var4 = Hud.begin(4, var1);
      if (var4 != 0) {
         try {
            var3.call(new Object[]{var1, var2});
         } finally {
            Hud.end(var4, var1);
         }
      }
   }

   @WrapMethod(method = "method_55801", require = 0)
   private void jjth$title(class_332 var1, class_9779 var2, Operation<Void> var3) {
      int var4 = Hud.begin(5, var1);
      if (var4 != 0) {
         try {
            var3.call(new Object[]{var1, var2});
         } finally {
            Hud.end(var4, var1);
         }
      }
   }

   @WrapMethod(method = "method_1749", require = 0)
   private void jjth$held(class_332 var1, Operation<Void> var2) {
      int var3 = Hud.begin(6, var1);
      if (var3 != 0) {
         try {
            var2.call(new Object[]{var1});
         } finally {
            Hud.end(var3, var1);
         }
      }
   }

   @WrapMethod(method = "method_1735", require = 0)
   private void jjth$vignette(class_332 var1, class_1297 var2, Operation<Void> var3) {
      int var4 = Hud.begin(7, var1);
      if (var4 != 0) {
         try {
            var3.call(new Object[]{var1, var2});
         } finally {
            Hud.end(var4, var1);
         }
      }
   }
}
