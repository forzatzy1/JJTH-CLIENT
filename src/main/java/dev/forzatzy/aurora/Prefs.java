package dev.forzatzy.aurora;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.UUID;

final class Prefs {
   static int key = 74;
   static int quick = 77;
   static final int[] slots = new int[24];
   static final boolean[] hud = new boolean[]{true, true, true};
   static final String[] displays = new String[]{"Clock", "Ping", "FPS"};
   static Path file;
   static boolean online;

   static int get(Properties var0, String var1, int var2, int var3, int var4) {
      try {
         int var5 = Integer.parseInt(var0.getProperty(var1));
         return var5 >= var3 && var5 <= var4 ? var5 : var2;
      } catch (Exception var6) {
         return var2;
      }
   }

   static void load(UUID var0) {
      file = Coins.dir().resolve("wheel-" + var0 + ".properties");
      Properties var1 = new Properties();
      if (Files.exists(file)) {
         try (InputStream var2 = Files.newInputStream(file)) {
            var1.load(var2);
         } catch (Exception var7) {
         }
      }

      online = Boolean.parseBoolean(AutoSharing.value(var1, "onlineCosmetics", "true"));
      key = get(var1, "wardrobe", 74, 32, 348);
      quick = get(var1, "wheel", 77, 32, 348);

      for (int var8 = 0; var8 < 3; var8++) {
         hud[var8] = Boolean.parseBoolean(var1.getProperty("show" + displays[var8], "true"));
      }

      if (key == quick) {
         key = 74;
         quick = 77;
      }

      for (int var9 = 0; var9 < 24; var9++) {
         slots[var9] = get(var1, "slot" + var9, var9 < 15 ? var9 + 8 : (var9 < 23 ? var9 - 15 : -1), -1, 42);
      }
   }

   static void save() {
      try {
         Files.createDirectories(file.getParent());
         Properties var0 = new Properties();
         AutoSharing.mark(var0);
         var0.setProperty("wardrobe", key + "");
         var0.setProperty("wheel", quick + "");

         for (int var1 = 0; var1 < 24; var1++) {
            var0.setProperty("slot" + var1, slots[var1] + "");
         }

         for (int var3 = 0; var3 < 3; var3++) {
            var0.setProperty("show" + displays[var3], hud[var3] + "");
         }

         var0.setProperty("onlineCosmetics", Boolean.toString(online));
         Bank.save(file, var0);
      } catch (Exception var2) {
         Aurora.locker.error = true;
      }
   }
}
