package dev.forzatzy.aurora;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_10055;
import net.minecraft.class_310;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_746;

public final class Aurora {
   public static final Locker locker = new Locker(FabricLoader.getInstance().getConfigDir().resolve("forzatzy-aurora-5.properties"));
   private static long start;
   private static int plays;

   static int playId() {
      return plays;
   }

   public static boolean mine(class_10055 var0) {
      class_746 var1 = class_310.method_1551().field_1724;
      return var1 != null
         && (Gallery.preview(var0) || (var1.method_5628() == var0.field_53528 || Link.peer(var0) != null) && !var0.field_53542 && !var0.field_53333);
   }

   public static void play() {
      start = System.nanoTime();
      plays = plays + 1 & 0xFF;
   }

   public static float elapsed() {
      return (float)(System.nanoTime() - start) * 1.0E-9F;
   }

   public static boolean nativeActive() {
      if (locker.get(3) < 0) {
         return false;
      } else if (elapsed() > 6.0F) {
         locker.stop();
         return false;
      } else {
         return true;
      }
   }

   private static float mix(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }

   private static void arm(class_630 var0, float var1, float var2, float var3, float var4) {
      var0.field_3654 = mix(var0.field_3654, var1, var4);
      var0.field_3675 = mix(var0.field_3675, var2, var4);
      var0.field_3674 = mix(var0.field_3674, var3, var4);
   }

   public static void nativePose(class_591 var0, class_10055 var1) {
      if (mine(var1)) {
         if (Gallery.preview(var1)) {
            var0.field_3392.field_3674 = 0.074F;
            var0.field_3397.field_3674 = -0.074F;
            var0.field_3392.field_3675 = 0.07F;
            var0.field_3397.field_3675 = -0.07F;
            var0.field_3401.field_3674 += 0.065F;
            var0.field_27433.field_3674 -= 0.065F;
         }

         boolean var4 = Gallery.small(var1);
         int var5 = Gallery.look(var1)[3];
         if (var5 >= 0) {
            Link.Peer var3 = Gallery.preview(var1) ? null : Link.peer(var1);
            float var2 = var4 ? Gallery.clock() : (var3 != null ? (float)(System.nanoTime() - var3.began()) * 1.0E-9F : elapsed());
            if (var4 || !(var2 > 6.0F)) {
               float var7 = var4 ? 1.0F : Math.clamp(Math.min(var2 * 5.0F, (6.0F - var2) * 4.0F), 0.0F, 1.0F);
               var7 = var7 * var7 * (3.0F - 2.0F * var7);
               float var8 = (float)Math.sin(6.0 * var2);
               float var9 = (float)Math.sin(10.0 * var2);
               class_630 var10 = var0.field_3401;
               class_630 var11 = var0.field_27433;
               class_630 var12 = var0.field_3398;
               switch (var5) {
                  case 0:
                     arm(var10, -2.95F, 0.0F, 0.58F + 0.46F * var9, var7);
                     var12.field_3674 = -0.1F * var7;
                     break;
                  case 1:
                     arm(var10, -1.5F + var8, 0.0F, 0.7F + 0.33F * var8, var7);
                     arm(var11, -1.5F - var8, 0.0F, -0.7F + 0.33F * var8, var7);
                     var0.field_3392.field_3674 = 0.19F * var8 * var7;
                     var0.field_3397.field_3674 = 0.19F * var8 * var7;
                     var0.field_3391.field_3675 += 0.2F * var8 * var7;
                     var12.field_3674 = 0.24F * var8 * var7;
                     var12.field_3654 += 0.12F * var9 * var7;
                     break;
                  case 2:
                     arm(var10, -1.52F, -1.18F, -0.3F, var7);
                     arm(var11, -1.95F, -1.45F, 0.0F, var7);
                     var12.field_3654 = mix(var12.field_3654, 0.65F + 0.06F * var8, var7);
                     var12.field_3675 = mix(var12.field_3675, -0.55F, var7);
                     var12.field_3674 = -0.22F * var7;
                     break;
                  case 3:
                     arm(var10, -2.6F + 0.35F * var9, 0.0F, 0.48F, var7);
                     arm(var11, -2.6F + 0.35F * var9, 0.0F, -0.48F, var7);
                     var12.field_3654 -= var7 * (0.25F + 0.12F * var9);
                     break;
                  case 4:
                     arm(var10, -2.52F, -0.24F, -0.28F, var7);
                     arm(var11, 0.0F, 0.0F, -0.08F, var7);
                     var12.field_3654 += 0.12F * var8 * var7;
                     break;
                  case 5:
                     arm(var10, 0.0F, 0.0F, 1.48F + 0.2F * var8, var7);
                     arm(var11, 0.0F, 0.0F, -1.48F - 0.2F * var8, var7);
                     var12.field_3674 += 0.16F * var8 * var7;
                     var0.field_3392.field_3654 += 0.34F * var8 * var7;
                     var0.field_3397.field_3654 -= 0.34F * var8 * var7;
                     break;
                  case 6:
                     float var15 = 0.55F + 0.4F * (float)Math.sin(3.0F * var2);
                     var12.field_3654 += var15 * 0.76F * var7;
                     var0.field_3391.field_3654 += var15 * 0.46F * var7;
                     var12.field_3656 += 3.0F * var15 * var7;
                     var12.field_3655 -= 4.0F * var15 * var7;
                     arm(var10, -0.72F * var15, 0.0F, 0.12F, var7);
                     arm(var11, -0.72F * var15, 0.0F, -0.12F, var7);
                     break;
                  case 7:
                     float var13 = (float)Math.sin(7.7 * var2);
                     var0.field_3392.field_3654 += var13 * 0.72F * var7;
                     var0.field_3397.field_3654 -= var13 * 0.72F * var7;
                     var0.field_3397.field_3674 = -0.17F * var7;
                     var0.field_3392.field_3674 = 0.17F * var7;
                     var0.field_3391.field_3675 += var13 * 0.21F * var7;
                     arm(var10, -0.7F - 0.85F * var13, 0.23F, 0.43F, var7);
                     arm(var11, -0.7F + 0.85F * var13, -0.23F, -0.43F, var7);
                     var12.field_3674 = -0.15F * var13 * var7;
               }
            }
         }
      }
   }

   public static boolean active() {
      return Moves.active();
   }

   public static void pose(class_591 var0, class_10055 var1) {
      Moves.pose(var0, var1);
   }
}
