package dev.forzatzy.aurora;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.joml.Matrix3x2f;

public final class Hud {
   static final int CROSS = 0;
   static final int ATTACK = 1;
   static final int BUFFS = 2;
   static final int SCORE = 3;
   static final int ACTION = 4;
   static final int TITLE = 5;
   static final int ITEM = 6;
   static final int SHADE = 7;
   static final int STATS = 8;
   static final int CPS = 9;
   static final int KEYS = 10;
   static final int POS = 11;
   static final int SPEED = 12;
   static final int FACING = 13;
   static final int SESSION = 14;
   static final int N = 15;
   static final String[] names = new String[]{
      "Crosshair",
      "Attack indicator",
      "Status effects",
      "Scoreboard",
      "Action bar",
      "Titles",
      "Held item",
      "Vignette",
      "Performance",
      "Clicks / sec",
      "Keystrokes",
      "Position",
      "Speed",
      "Facing",
      "Session time"
   };
   static final int[] widths = new int[]{16, 18, 75, 96, 100, 138, 89, 0, 141, 78, 56, 125, 61, 60, 62};
   static final int[] heights = new int[]{16, 7, 25, 80, 11, 38, 11, 0, 10, 14, 37, 14, 14, 14, 14};
   static final int VW = 656;
   static final int VH = 369;
   static final float Z = 1.36F;
   static Hud.Part[][] layouts = new Hud.Part[][]{defaults(), defaults(), defaults()};
   static boolean snap = true;
   static boolean loaded;
   static int profile;
   static String warning = "";
   static final Matrix3x2f affine = new Matrix3x2f();
   static final long[][] clicks = new long[2][128];
   static final int[] head = new int[2];

   static Hud.Part[] defaults() {
      Hud.Part[] var0 = new Hud.Part[15];

      for (int var1 = 0; var1 < 15; var1++) {
         var0[var1] = new Hud.Part(var1);
      }

      return var0;
   }

   static Hud.Part[] copy(Hud.Part[] var0) {
      Hud.Part[] var1 = new Hud.Part[15];

      for (int var2 = 0; var2 < 15; var2++) {
         var1[var2] = new Hud.Part(var0[var2]);
      }

      return var1;
   }

   static Path path() {
      return Coins.dir().resolve("hud.properties");
   }

   static void load() {
      if (!loaded) {
         loaded = true;

         try {
            Path var0 = path();
            if (!Files.isRegularFile(var0)) {
               return;
            }

            Properties var1 = new Properties();

            try (InputStream var2 = Files.newInputStream(var0)) {
               var1.load(var2);
            }

            profile = Math.clamp((long)Integer.parseInt(var1.getProperty("profile", "0")), 0, 2);
            snap = Boolean.parseBoolean(var1.getProperty("snap", "true"));

            for (int var8 = 0; var8 < 3; var8++) {
               for (int var3 = 0; var3 < 15; var3++) {
                  layouts[var8][var3] = new Hud.Part(var3).load(var1.getProperty(var8 + "." + var3));
               }
            }
         } catch (Exception var7) {
            warning = "Unable to read the saved layout.";
         }
      }
   }

   static void save() {
      try {
         Path var0 = path();
         Files.createDirectories(var0.getParent());
         Path var1 = var0.resolveSibling("hud.tmp");
         Properties var2 = new Properties();
         var2.setProperty("profile", profile + "");
         var2.setProperty("snap", snap + "");

         for (int var3 = 0; var3 < 3; var3++) {
            for (int var4 = 0; var4 < 15; var4++) {
               var2.setProperty(var3 + "." + var4, layouts[var3][var4].data());
            }
         }

         try (OutputStream var9 = Files.newOutputStream(var1)) {
            var2.store(var9, "JJTH HUD layouts");
         }

         Files.move(var1, var0, StandardCopyOption.REPLACE_EXISTING);
         warning = "";
      } catch (Exception var8) {
         warning = "HUD changed but could not be saved.";
      }
   }

   static Hud.Part[] parts() {
      load();
      return layouts[profile];
   }

   static Hud.Part part(int var0) {
      return parts()[var0];
   }

   static float anchorX(int var0, float var1) {
      return switch (var0) {
         case 2 -> var1 - 38.0F;
         case 3 -> var1 - 49.0F;
         default -> (int)(var1 / 2.0F);
         case 9 -> 47.0F;
         case 10, 11, 12, 13, 14 -> 68.0F;
      };
   }

   static float anchorY(int var0, float var1) {
      return switch (var0) {
         case 1 -> (int)(var1 / 2.0F) + 11;
         case 2 -> 14.0F;
         case 3 -> var1 * 0.43F;
         case 4 -> var1 - 64.0F;
         case 5 -> (int)(var1 / 2.0F) - 10;
         case 6 -> var1 - 52.0F;
         default -> (int)(var1 / 2.0F);
         case 8 -> 11.0F;
         case 9 -> 15.0F;
         case 10 -> 48.0F;
         case 11 -> 81.0F;
         case 12 -> 98.0F;
         case 13 -> 115.0F;
         case 14 -> 132.0F;
      };
   }

   static float bounded(float var0, float var1, float var2) {
      return var2 * 2.0F >= var1 ? var1 / 2.0F : Math.max(var2, Math.min(var1 - var2, var0));
   }

   static float dest(int var0, boolean var1, float var2, float var3, float var4) {
      Hud.Part var5 = part(var0);
      int var6 = var1 ? var5.x : var5.y;
      float var7 = var6 < 0 ? var3 : var6 * var2 / (var1 ? 656 : 369);
      return var6 < 0 && var5.scale == 100 ? var3 : bounded(var7, var2, (var1 ? widths[var0] : heights[var0]) * var4 * var5.scale * 0.005F + 1.0F);
   }

   static int pos(int var0, boolean var1) {
      int var2 = var1 ? 656 : 369;
      return Math.round(dest(var0, var1, var2, 1.36F * (var1 ? anchorX(var0, var2 / 1.36F) : anchorY(var0, var2 / 1.36F)), 1.36F));
   }

   static int half(int var0, boolean var1) {
      return Math.round((var1 ? widths[var0] : heights[var0]) * 1.36F * part(var0).scale * 0.005F);
   }

   public static int begin(int var0, class_332 var1) {
      Hud.Part var2 = part(var0);
      if (var2.visible && (var0 < 9 || !Widgets.duplicates(var0))) {
         if (var0 != 7 && (var2.x >= 0 || var2.scale != 100)) {
            float var3 = var1.method_51421();
            float var4 = var1.method_51443();
            float var5 = anchorX(var0, var3);
            float var6 = anchorY(var0, var4);
            float var7 = var2.scale * 0.01F;
            affine.m00 = affine.m11 = var7;
            affine.m01 = affine.m10 = 0.0F;
            affine.m20 = dest(var0, true, var3, var5, 1.0F) - var5 * var7;
            affine.m21 = dest(var0, false, var4, var6, 1.0F) - var6 * var7;
            var1.method_51448().pushMatrix().mul(affine);
            return 2;
         } else {
            return 1;
         }
      } else {
         return 0;
      }
   }

   public static void end(int var0, class_332 var1) {
      if (var0 == 2) {
         var1.method_51448().popMatrix();
      }
   }

   public static void click(int var0, int var1) {
      if (var1 == 1 && var0 >= 0 && var0 <= 1 && class_310.method_1551().field_1755 == null) {
         clicks[var0][head[var0]++ & 127] = System.nanoTime();
      }
   }

   static int rate(int var0, long var1) {
      int var3 = 0;

      for (long var7 : clicks[var0]) {
         if (var7 != 0L && var1 - var7 < 1000000000L) {
            var3++;
         }
      }

      return var3;
   }

   public static void draw(class_332 var0) {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1724 != null
         && var1.field_1687 != null
         && !var1.field_1690.field_1842
         && !(var1.field_1755 instanceof Wardrobe)
         && !(var1.field_1755 instanceof QuickWheel)) {
         Widgets.sample();
         ItemScales.counter(var0, var1);
         Readout.draw(var0, var1);
         int var2 = 0;
         if (var2 != 0) {
            try {
               Stats.draw(var0);
            } finally {
               end(var2, var0);
            }
         }

         var2 = begin(9, var0);
         if (var2 != 0) {
            try {
               long var3 = System.nanoTime();
               String var5 = rate(0, var3) + " | " + rate(1, var3) + " CPS";
               int var6 = var1.field_1772.method_1727(var5);
               var0.method_25294(8, 8, 86, 22, -1425336534);
               var0.method_25294(8, 8, 10, 22, -8133121);
               var0.method_51433(var1.field_1772, var5, 47 - var6 / 2, 11, -1049601, true);
            } finally {
               end(var2, var0);
            }
         }
      }
   }

   static final class Part {
      int scale = 100;
      int x = -1;
      int y = -1;
      boolean visible = true;
      boolean locked;

      Part(int var1) {
         this.visible = var1 < 9;
      }

      Part(Hud.Part var1) {
         this.x = var1.x;
         this.y = var1.y;
         this.scale = var1.scale;
         this.visible = var1.visible;
         this.locked = var1.locked;
      }

      String data() {
         return this.x + "," + this.y + "," + this.scale + "," + this.visible + "," + this.locked;
      }

      Hud.Part load(String var1) {
         if (var1 == null) {
            return this;
         } else {
            try {
               String[] var2 = var1.split(",");
               if (var2.length != 5) {
                  return this;
               }

               int var3 = Integer.parseInt(var2[0]);
               int var4 = Integer.parseInt(var2[1]);
               int var5 = Integer.parseInt(var2[2]);
               if (var3 < -1 || var3 > 656 || var4 < -1 || var4 > 369 || var5 < 50 || var5 > 200 || var3 == -1 && var4 != -1 || var4 == -1 && var3 != -1) {
                  return this;
               }

               this.x = var3;
               this.y = var4;
               this.scale = var5;
               this.visible = Boolean.parseBoolean(var2[3]);
               this.locked = Boolean.parseBoolean(var2[4]);
            } catch (NumberFormatException var6) {
            }

            return this;
         }
      }
   }
}
