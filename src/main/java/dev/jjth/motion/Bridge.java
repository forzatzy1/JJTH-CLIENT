package dev.jjth.motion;

import dev.forzatzy.aurora.Moves;
import java.io.IOException;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_1109;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_591;

public final class Bridge {
   private static final Motion.Clip[] library = new Motion.Clip[20];

   public static float duration(int var0) {
      return Catalog.SECONDS[var0];
   }

   public static synchronized Motion.Clip get(int var0) {
      if (var0 < 0 || var0 >= 20) {
         return null;
      } else {
         if (library[var0] == null) {
            try {
               library[var0] = new Motion.Clip(var0, -1);
            } catch (IOException var2) {
               throw new IllegalStateException("JJTH track " + var0, var2);
            }
         }

         return library[var0];
      }
   }

   public static Motion.Clip lookup(class_10017 var0) {
      return var0 instanceof class_10055 var1 ? get(Moves.id(var1) - 23) : null;
   }

   public static boolean present(Motion.Clip var0, class_10055 var1) {
      return var0 != null;
   }

   public static float frame(Motion.Clip var0, class_10055 var1, boolean var2) {
      return Moves.tick(var1, var0.frames.length - 1, var2);
   }

   public static boolean animate(int var0, class_591 var1, class_10055 var2) {
      Motion.Clip var3 = get(var0);
      if (var3 == null) {
         return false;
      } else {
         float var4 = frame(var3, var2, false);
         if (var4 >= 0.0F && var4 < var3.frames.length - 1) {
            Motion.animate(var1, var3, var4);
         }

         return true;
      }
   }

   public static void audio(int var0) {
      Motion.stop();
      if (var0 >= 0 && var0 < 20 && Motion.sound) {
         class_310 var1 = class_310.method_1551();
         if (var1.field_1724 != null) {
            class_2960 var2 = Motion.id("clip" + Motion.number(var0));
            Motion.playing = class_1109.method_4758(class_3414.method_47908(var2), 1.0F);
            var1.method_1483().method_4873(Motion.playing);
         }
      }
   }
}
