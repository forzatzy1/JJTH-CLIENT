package dev.forzatzy.aurora;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.WeakHashMap;
import net.minecraft.class_10039;
import net.minecraft.class_1661;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_7923;
import org.joml.Matrix3x2f;

public final class ItemScales {
   static final int[] MIN = new int[]{10, 10, 50, 25, 10};
   static final int[] MAX = new int[]{100, 150, 250, 400, 250};
   static final int[] DEFAULT = new int[]{40, 75, 100, 150, 100};
   static final int[] scale = (int[])DEFAULT.clone();
   static final boolean[] on = new boolean[]{true, true, false, true, true};
   static final Set<String> chosen = new TreeSet<>();
   static volatile boolean all;
   static int place = 1;
   static boolean sound = true;
   static String warning = "";
   private static boolean loaded;
   private static final Map<class_10039, Float> drops = Collections.synchronizedMap(new WeakHashMap<>());
   static final String[] key = new String[]{"pop", "hand", "count", "drops", "heldItem"};

   static void defaults() {
      System.arraycopy(DEFAULT, 0, scale, 0, 5);

      for (int var0 = 0; var0 < 5; var0++) {
         on[var0] = var0 != 2;
      }

      chosen.clear();
      chosen.add("minecraft:totem_of_undying");
      place = 1;
      all = false;
   }

   private static int integer(Properties var0, String var1, int var2, int var3, int var4) {
      try {
         return Math.clamp((long)Integer.parseInt(var0.getProperty(var1)), var3, var4);
      } catch (Exception var6) {
         return var2;
      }
   }

   private static Path path() {
      return Coins.dir().resolve("item-scales.properties");
   }

   static void load() {
      if (!loaded) {
         defaults();
         loaded = true;

         try {
            if (!Files.isRegularFile(path())) {
               return;
            }

            Properties var0 = new Properties();

            try (InputStream var1 = Files.newInputStream(path())) {
               var0.load(var1);
            }

            for (int var8 = 0; var8 < 5; var8++) {
               scale[var8] = integer(var0, key[var8] + ".percent", scale[var8], MIN[var8], MAX[var8]);
               on[var8] = Boolean.parseBoolean(var0.getProperty(key[var8] + ".on", Boolean.toString(on[var8])));
            }

            place = integer(var0, "count.position", 1, 0, 3);
            sound = Boolean.parseBoolean(var0.getProperty("motion.sound", "true"));
            all = Boolean.parseBoolean(var0.getProperty("drops.all", "false"));
            if (var0.containsKey("drops.items")) {
               chosen.clear();

               for (String var4 : var0.getProperty("drops.items").split(",")) {
                  if (var4.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) {
                     chosen.add(var4);
                  }
               }
            }
         } catch (Exception var7) {
            warning = "Could not load your item settings.";
         }
      }
   }

   static void save() {
      Properties var0 = new Properties();

      for (int var1 = 0; var1 < 5; var1++) {
         var0.setProperty(key[var1] + ".percent", scale[var1] + "");
         var0.setProperty(key[var1] + ".on", on[var1] + "");
      }

      var0.setProperty("count.position", place + "");
      var0.setProperty("motion.sound", sound + "");
      var0.setProperty("drops.all", all + "");
      var0.setProperty("drops.items", String.join(",", chosen));

      try {
         Path var9 = path();
         Files.createDirectories(var9.getParent());
         Path var2 = var9.resolveSibling("item-scales.tmp");

         try (OutputStream var3 = Files.newOutputStream(var2)) {
            var0.store(var3, "JJTH item settings");
         }

         Files.move(var2, var9, StandardCopyOption.REPLACE_EXISTING);
         warning = "";
      } catch (Exception var8) {
         warning = "Could not save your item settings.";
      }
   }

   static boolean totem(class_1799 var0) {
      return var0 != null && !var0.method_7960() && var0.method_7909() == class_1802.field_8288;
   }

   public static float pop(class_1799 var0) {
      load();
      return on[0] && totem(var0) ? scale[0] / 100.0F : 1.0F;
   }

   public static float hand(class_1799 var0) {
      return ItemTools.hand(var0);
   }

   static String id(class_1792 var0) {
      return class_7923.field_41178.method_10221(var0).toString();
   }

   static float factor(String var0) {
      return !on[3] || !all && !chosen.contains(var0) ? 1.0F : scale[3] / 100.0F;
   }

   public static void tag(class_10039 var0, class_1799 var1) {
      load();
      float var2 = on[3] && var1 != null && !var1.method_7960() ? factor(all ? "" : id(var1.method_7909())) : 1.0F;
      if (var2 == 1.0F) {
         drops.remove(var0);
      } else {
         drops.put(var0, var2);
      }
   }

   public static float drop(class_10039 var0) {
      Float var1 = drops.get(var0);
      return var1 == null ? 1.0F : var1;
   }

   public static void push(class_4587 var0, float var1) {
      var0.method_22903();
      if (var1 != 1.0F) {
         var0.method_22905(var1, var1, var1);
      }
   }

   static void transform(class_332 var0, float var1, float var2, float var3, float var4) {
      Matrix3x2f var5 = new Matrix3x2f();
      var5.m00 = var3;
      var5.m11 = var4;
      var5.m20 = var1;
      var5.m21 = var2;
      var0.method_51448().pushMatrix().mul(var5);
   }

   static int count(class_1661 var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.method_5439(); var2++) {
         class_1799 var3 = var0.method_5438(var2);
         if (totem(var3)) {
            var1 += var3.method_7947();
         }
      }

      return var1;
   }

   static void counter(class_332 var0, class_310 var1) {
      LiveLayout.counter(var0, var1);
   }
}
