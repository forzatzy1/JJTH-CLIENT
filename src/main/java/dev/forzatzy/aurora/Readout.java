package dev.forzatzy.aurora;

import java.lang.ref.WeakReference;
import java.util.Locale;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_332;
import net.minecraft.class_746;

final class Readout {
   static final String[] samples = new String[]{"", "XYZ  82  64  -316", "5.62 m/s", "NW  135°", "01:26:42"};
   static final String[] bearings = new String[]{"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
   static long start;
   static WeakReference<Object> playerId = new WeakReference<>(null);

   static void example(Panel var0) {
      for (int var1 = 0; var1 < 4; var1++) {
         int var2 = var1 == 0 ? 0 : (var1 - 2) * 29;
         int var3 = var1 == 0 ? -14 : 14;
         var0.box(var2 - 13, var3 - 12, 26, 25, 5, var1 == 0 ? 8709631 : 2242900);
         var0.center("WASD".substring(var1, var1 + 1), var2, var3, 14, var1 == 0 ? 1057082 : 15989503, true, 23);
      }
   }

   static void draw(class_332 var0, class_310 var1) {
      class_746 var2 = var1.field_1724;
      if (playerId.get() != var2) {
         start = System.nanoTime();
         playerId = new WeakReference<>(var2);
      }

      for (int var3 = 10; var3 < 15; var3++) {
         int var4 = Hud.begin(var3, var0);
         if (var4 != 0) {
            try {
               int var5 = Math.round(Hud.anchorX(var3, var0.method_51421()));
               int var6 = Math.round(Hud.anchorY(var3, var0.method_51443()));
               if (var3 != 10) {
                  String var17 = switch (var3) {
                     case 11 -> "XYZ  "
                        + (int)Math.floor(var2.method_23317())
                        + "  "
                        + (int)Math.floor(var2.method_23318())
                        + "  "
                        + (int)Math.floor(var2.method_23321());
                     case 12 -> {
                        long var20 = Math.round(Math.hypot(var2.method_23317() - var2.field_6014, var2.method_23321() - var2.field_5969) * 2000.0);
                        yield var20 / 100L + "." + (var20 % 100L < 10L ? "0" : "") + var20 % 100L + " m/s";
                     }
                     case 13 -> {
                        int var19 = Math.floorMod(Math.round(var2.method_36454()) + 180, 360) - 180;
                        yield bearings[Math.floorMod(Math.round(var19 / 45.0F), 8)] + "  " + var19 + "°";
                     }
                     default -> {
                        long var18 = (System.nanoTime() - start) / 1000000000L;
                        yield String.format(Locale.ROOT, "%02d:%02d:%02d", var18 / 3600L, var18 / 60L % 60L, var18 % 60L);
                     }
                  };
                  int var21 = var1.field_1772.method_1727(var17);
                  var0.method_25294(var5 - var21 / 2 - 5, var6 - 7, var5 + var21 / 2 + 5, var6 + 7, -1391912658);
                  var0.method_25294(var5 - var21 / 2 - 5, var6 - 7, var5 - var21 / 2 - 3, var6 + 7, -8199169);
                  var0.method_51433(var1.field_1772, var17, var5 - var21 / 2, var6 - 4, -787713, true);
               } else {
                  class_315 var7 = var1.field_1690;

                  for (int var8 = 0; var8 < 4; var8++) {
                     class_304 var9 = switch (var8) {
                        case 0 -> var7.field_1894;
                        case 1 -> var7.field_1913;
                        case 2 -> var7.field_1881;
                        default -> var7.field_1849;
                     };
                     int var10 = var5 + (var8 == 0 ? 0 : (var8 - 2) * 19);
                     int var11 = var6 + (var8 == 0 ? -10 : 9);
                     boolean var12 = var9.method_1434();
                     var0.method_25294(var10 - 9, var11 - 9, var10 + 8, var11 + 8, var12 ? -292951297 : -1157031634);
                     String var13 = var9.method_16007().getString();
                     if (var13.isBlank() || var1.field_1772.method_1727(var13) > 15) {
                        var13 = "WASD".substring(var8, var8 + 1);
                     }

                     var0.method_51433(var1.field_1772, var13, var10 - var1.field_1772.method_1727(var13) / 2, var11 - 4, var12 ? -16181464 : -787713, false);
                  }
               }
            } finally {
               Hud.end(var4, var0);
            }
         }
      }
   }
}
