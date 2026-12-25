package dev.forzatzy.aurora;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_634;
import net.minecraft.class_640;

public final class Stats {
   static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);
   static long sampled = Long.MIN_VALUE;
   static String time = "";
   static String fps = "";
   static String ping = "";
   static int signal;
   static int latency = -1;
   private static final Map<Wardrobe, boolean[]> previous = new WeakHashMap<>();

   static int readLatency(class_310 var0) {
      if (var0.method_1542()) {
         return 0;
      } else {
         class_634 var1 = var0.method_1562();
         if (var1 == null) {
            return -1;
         } else {
            class_640 var2 = var1.method_2871(var0.field_1724.method_5667());
            return var2 == null ? -1 : var2.method_2959();
         }
      }
   }

   public static void draw(class_332 var0) {
      class_310 var1 = class_310.method_1551();
      boolean[] var2 = Widgets.performance(Prefs.hud);
      if (var1.field_1724 != null
         && var1.field_1687 != null
         && !var1.field_1690.field_1842
         && !(var1.field_1755 instanceof Wardrobe)
         && !(var1.field_1755 instanceof QuickWheel)
         && (var2[0] || var2[1] || var2[2])) {
         long var3 = System.nanoTime() / 250000000L;
         if (sampled != var3) {
            sampled = var3;
            time = CLOCK.format(LocalTime.now());
            fps = Math.max(0, var1.method_47599()) + " fps";
            latency = readLatency(var1);
            ping = latency < 0 ? "-- ms" : latency + " ms";
            signal = latency < 0 ? 0 : (latency < 80 ? 4 : (latency < 150 ? 3 : (latency < 250 ? 2 : 1)));
         }

         class_327 var5 = var1.field_1772;
         byte var6 = 11;
         int var7 = (var2[0] ? var5.method_1727(time) + var6 : 0)
            + (var2[1] ? var5.method_1727(ping) + 16 + var6 : 0)
            + (var2[2] ? var5.method_1727(fps) + var6 : 0)
            - var6;
         int var8 = (var0.method_51421() - var7) / 2;
         byte var9 = 7;
         if (var2[0]) {
            var0.method_51433(var5, time, var8, var9, -724225, true);
            var8 += var5.method_1727(time) + var6;
         }

         if (var2[1]) {
            for (int var10 = 0; var10 < 4; var10++) {
               int var11 = 2 + 2 * var10;
               int var12 = var8 + 3 * var10;
               var0.method_25294(var12 + 1, var9 + 9 - var11, var12 + 3, var9 + 9, -1340598231);
               var0.method_25294(var12, var9 + 8 - var11, var12 + 2, var9 + 8, var10 < signal ? (signal == 1 ? -23698 : -3554571) : -1787530361);
            }

            var8 += 16;
            var0.method_51433(var5, ping, var8, var9, -724225, true);
            var8 += var5.method_1727(ping) + var6;
         }

         if (var2[2]) {
            var0.method_51433(var5, fps, var8, var9, -724225, true);
         }
      }
   }

   static void boost(Wardrobe var0, int var1, int var2, String var3, String var4, boolean var5, Runnable var6) {
      var0.p.text(var3, var1, var2 - 10, 18, 15987199, true);
      var0.p.text(var4, var1, var2 + 15, 15, 11052479, false);
      var0.p.switcher(759, var2 - 15, var5, var6);
   }

   static void undo(Wardrobe var0) {
      boolean[] var1 = previous.get(var0);
      if (var1 != null) {
         System.arraycopy(var1, 0, Prefs.hud, 0, 3);
         Prefs.save();
         var0.p.dirty = true;
      }
   }

   static void settings(Wardrobe var0) {
      previous.computeIfAbsent(var0, var0x -> (boolean[])Prefs.hud.clone());
      Panel var1 = var0.p;
      var1.card(857, 117, 331, 178);

      for (int var2 = 0; var2 < 3; var2++) {
         int var3 = var2;
         int var4 = 147 + var2 * 59;
         var1.text(Prefs.displays[var3], 881, var4, 18, 15987199, true);
         var1.switcher(1107, var4 - 15, Prefs.hud[var3], () -> {
            Prefs.hud[var3] = !Prefs.hud[var3];
            Prefs.save();
            var1.dirty = true;
         });
         if (var2 < 2) {
            var1.box(878, var4 + 29, 287, 1, 0, 3157568);
         }
      }
   }
}
