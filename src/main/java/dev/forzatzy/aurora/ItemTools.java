package dev.forzatzy.aurora;

import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_332;
import net.minecraft.class_7923;
import org.joml.Matrix3x2f;

final class ItemTools {
   static class_1799[] icons;

   static class_1799 icon(int var0) {
      if (icons == null) {
         icons = new class_1799[5];

         for (int var1 = 0; var1 < 3; var1++) {
            icons[var1] = class_1802.field_8288.method_7854();
         }

         for (class_1792 var2 : class_7923.field_41178) {
            String var3 = ItemScales.id(var2);
            if ("minecraft:netherite_spear".equals(var3)) {
               icons[3] = var2.method_7854();
            }

            if ("minecraft:mace".equals(var3)) {
               icons[4] = var2.method_7854();
            }
         }
      }

      return icons[var0];
   }

   static float hand(class_1799 var0) {
      ItemScales.load();
      if (var0 != null && !var0.method_7960()) {
         int var1 = ItemScales.totem(var0) ? 1 : 4;
         return ItemScales.on[var1] ? ItemScales.scale[var1] * 0.01F : 1.0F;
      } else {
         return 1.0F;
      }
   }

   static void brand(class_332 var0, int var1, int var2) {
      TitleGarden.sprite(var0, new Matrix3x2f(), TitleGarden.texture("hudbrand"), 200, 27, 0, 0, 200, 27, var1, var2, 96.0, 0.0, 0.0, 13.0, -1);
   }
}
