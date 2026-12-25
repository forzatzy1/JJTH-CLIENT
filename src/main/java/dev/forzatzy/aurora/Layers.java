package dev.forzatzy.aurora;

import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_591;

final class Layers {
   static int current;

   static int which() {
      return current;
   }

   static int which(class_10055 var0) {
      return current;
   }

   static float fit(float var0) {
      class_437 var1 = class_310.method_1551().field_1755;
      int var2 = Loadout.mask() & 2147483647;
      if (var1 instanceof Wardrobe var3) {
         if (var3.plain) {
            return var0;
         }

         if (var3.tab == 7 && Shop.tryOn) {
            var2 = Sets.with(var2, Extras.selected);
         }
      }

      float var4 = PetRuntime.fit(
         (var2 & 2) != 0 ? 0.75F : ((var2 & 262144) != 0 ? 0.77F : ((var2 & 128) != 0 ? 0.82F : ((var2 & 524032) != 0 ? 0.84F : (var2 != 0 ? 0.91F : 1.0F)))),
         var2
      );
      return var0 * (var1 instanceof class_433 && var2 != 0 ? var4 * 0.9F : var4);
   }

   static void render(class_4587 var0, class_11659 var1, class_10055 var2, class_591 var3) {
      if (!var2.field_53333 && !var2.field_53542 && !Dance.small(var2) && Aurora.mine(var2)) {
         int var4 = Loadout.visible(var2) & 2147483647;
         PetRuntime.render(
            var0,
            var1,
            var2,
            Festival.mask(var4, Gallery.preview(var2), class_310.method_1551().field_1724.method_5628(), var2.field_53528, Link.peerSequence(var2))
         );
         if (var4 != 0) {
            double var5 = Aurora.locker.reduce ? 0.0 : System.nanoTime() * 1.0E-9;
            Radiant.draw(var0, var1, var4, var5);
            var4 = Styles.originalAura(var4);
            if ((var4 & 1) != 0) {
               current = 0;
               Effects.render(var0, var1, var2);
            } else if ((var4 & 33030145) != 0) {
               Orbit.spiral(var0, var1, Integer.numberOfTrailingZeros(var4 & 33030145), var5);
            }

            if ((var4 & 512) != 0) {
               float var7 = PetRuntime.oldX(var2) + 0.09F * (float)Math.sin(var5 * 1.8);
               float var8 = -0.01F + 0.075F * (float)Math.cos(3.0 * var5);
               boolean var9 = Math.sin(12.0 * var5) > 0.0;
               class_2960 var10 = var9 ? Sprites.q.push(0, Sprites.flutter) : Sprites.p.push(0, Sprites.pet);
               billboard(var0, var1, var10, var7, var8, -0.06F, 0.217F);
            }

            if ((var4 & 260350) != 0) {
               var0.method_22903();

               try {
                  Dance.root(var3, var0, var2);
                  Dance.attachCape(var3.field_3391, var0, var2);
                  if ((var4 & 260096) != 0) {
                     Back.render(var0, var1, var2, Styles.back(var4 & 260096), var5);
                  }

                  if ((var4 & 252) != 0) {
                     current = Integer.numberOfTrailingZeros(var4 & 252);
                     Effects.render(var0, var1, var2);
                  }

                  if ((var4 & 2) != 0) {
                     class_2960 var27 = Sprites.w.push(0, Sprites.wings);
                     float var29 = (float)Math.sin(4.0 * var5);
                     Effects.panel(var0, var1, Effects.animate(1), 0.0F, 0.47F, -0.22F, 0.72F, 0.475F, false);
                     Effects.panel(var0, var1, var27, 0.0F, 1.19F + 0.055F * var29, -0.97F - 0.095F * var29, 1.33F + 0.055F * var29, 0.39F, false);
                  }
               } finally {
                  var0.method_22909();
               }
            }

            if ((var4 & 263424) != 0) {
               var0.method_22903();

               try {
                  Dance.Motion var28 = Dance.sample(var2);
                  if (var28 != null && var28.bones() != null) {
                     var28.back().apply(var0);
                  }

                  var0.method_22903();

                  try {
                     Dance.root(var3, var0, var2);
                     var3.field_3398.method_22703(var0);
                     float var30 = -0.69F + 0.025F * (float)Math.sin(2.6 * var5);
                     if ((var4 & 262144) != 0) {
                        Orbit.note(var0, var1, var5);
                     } else if ((var4 & 1024) != 0) {
                        Hearts.draw(var0, var1, var5, var30);
                     } else {
                        billboard(var0, var1, Sprites.h.push(0, Sprites.halo), 0.0F, var30, 0.0F, 0.435F);
                     }
                  } finally {
                     var0.method_22909();
                  }
               } finally {
                  var0.method_22909();
               }
            }
         }
      }
   }

   static void billboard(class_4587 var0, class_11659 var1, class_2960 var2, float var3, float var4, float var5, float var6) {
      var1.method_73483(
         var0,
         class_12249.method_76002(var2),
         (var4x, var5x) -> {
            Effects.Sprites var6x = new Effects.Sprites(var4x, var5x);

            for (int var7 = 0; var7 < 4; var7++) {
               float var8 = var7 != 1 && var7 != 2 ? 0.0F : 1.0F;
               float var9 = var7 >= 2 ? 1.0F : 0.0F;
               float var10 = (2.0F * var8 - 1.0F) * var6;
               float var11 = (2.0F * var9 - 1.0F) * var6;
               Effects.vertex(
                  var5x,
                  var4x,
                  var3 + var10 * var6x.rx + var11 * var6x.dx,
                  var4 + var10 * var6x.ry + var11 * var6x.dy,
                  var5 + var10 * var6x.rz + var11 * var6x.dz,
                  var8,
                  var9,
                  255
               );
            }
         }
      );
   }
}
