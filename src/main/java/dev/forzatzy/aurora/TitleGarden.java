package dev.forzatzy.aurora;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.class_10799;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_442;
import net.minecraft.class_7920;
import net.minecraft.class_8685;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;

public final class TitleGarden implements Garden.Paint, Storm.Live {
   private static TitleGarden current;
   private static boolean original;
   private static boolean paused;
   private static boolean failed;
   private static double clock;
   private final class_442 screen;
   private final int w;
   private final int h;
   private final class_339[] actions = new class_339[5];
   private final double[] blends = new double[7];
   private final List<TitleGarden.Saved> saved = new ArrayList<>();
   private final Matrix3x2f affine = new Matrix3x2f();
   private final class_2960[] textures = new class_2960[]{
      texture("river"),
      texture("ornaments"),
      texture("traveler"),
      texture("logo"),
      texture("winter_ui"),
      texture("emote_dial"),
      texture("angkor"),
      texture("krama"),
      texture("selector"),
      texture("jade")
   };
   private final int[] widths = new int[]{1672, 1024, 64, 1266, 2048, 2048, 1672, 1536, 2048, 2048};
   private final int[] heights = new int[]{941, 1024, 64, 1243, 2048, 2048, 941, 864, 2880, 2048};
   private class_332 graphics;
   private Supplier<class_8685> skins;
   private String name = "Player";
   private boolean slim;
   private boolean ready;
   private boolean placed;
   private long last;
   private final TitleEmotes emotes;

   private static int wheelKey(class_310 var0) {
      try {
         UUID var1 = var0.method_1548().method_44717();
         Path var2 = Coins.dir().resolve("wheel-" + var1 + ".properties");
         if (Files.isRegularFile(var2)) {
            Properties var3 = new Properties();

            try (InputStream var4 = Files.newInputStream(var2)) {
               var3.load(var4);
            }

            int var10 = Prefs.get(var3, "wheel", 77, 32, 348);
            if (var10 != Prefs.get(var3, "wardrobe", 74, 32, 348)) {
               return var10;
            }
         }
      } catch (RuntimeException | IOException var9) {
      }

      return 77;
   }

   static boolean key(class_442 var0, int var1) {
      TitleGarden var2 = current;
      if (var2 != null && var2.screen == var0 && var2.ready && var2.placed && !original && !failed) {
         boolean var3 = var2.emotes.open && var1 >= 49 && var1 <= 56 && var1 != var2.emotes.shortcut;
         boolean var4 = var2.emotes.key(var1);
         if (var4 && var3) {
            paused = false;
         }

         return var4;
      } else {
         return false;
      }
   }

   static class_2960 texture(String var0) {
      return class_2960.method_60655("jjth", "textures/garden/" + var0 + ".png");
   }

   private static int slot(class_339 var0) {
      class_2561 var1 = var0.method_25369();
      String var2 = var1.method_10851() instanceof class_2588 var3 ? var3.method_11022() : "";

      byte var6 = switch (var2) {
         case "menu.singleplayer" -> 0;
         case "menu.multiplayer" -> 1;
         case "menu.online", "menu.realms", "menu.minecraftRealms" -> 2;
         case "menu.options" -> 3;
         case "menu.quit" -> 4;
         default -> -1;
      };
      if (var6 >= 0) {
         return var6;
      } else {
         String var7 = var1.getString().trim();

         return switch (var7) {
            case "Singleplayer" -> 0;
            case "Multiplayer" -> 1;
            case "Realms", "Minecraft Realms" -> 2;
            case "Options", "Options...", "Options…" -> 3;
            case "Quit Game" -> 4;
            default -> -1;
         };
      }
   }

   private TitleGarden(class_442 var1) {
      this.emotes = new TitleEmotes(clock);
      this.screen = var1;
      this.w = var1.field_22789;
      this.h = var1.field_22790;

      for (Object var3 : var1.method_25396()) {
         if (var3 instanceof class_339 var4) {
            int var5 = var4.field_22764 ? slot(var4) : -1;
            if (var5 >= 0 && this.actions[var5] != null) {
               var5 = -1;
            }

            if (var5 >= 0) {
               this.actions[var5] = var4;
            }

            this.saved.add(new TitleGarden.Saved(var4, var5));
         }
      }

      this.ready = this.actions[0] != null && this.actions[1] != null && this.actions[3] != null && this.actions[4] != null;
      if (this.ready) {
         class_310 var7 = class_310.method_1551();
         this.emotes.shortcut = wheelKey(var7);

         try {
            String var8 = var7.method_1548().method_1676();
            if (var8 != null && !var8.isBlank()) {
               this.name = var8.substring(0, Math.min(16, var8.length()));
            }

            this.skins = var7.method_1582().method_73544(var7.method_53462(), false);
         } catch (LinkageError | RuntimeException var6) {
            this.skins = null;
         }
      }
   }

   private void arrange() {
      this.placed = true;

      for (TitleGarden.Saved var2 : this.saved) {
         if (var2.slot < 0) {
            var2.widget.field_22764 = false;
         } else {
            Garden.Rect var3 = Garden.button(var2.slot, this.w, this.h);
            var2.widget.method_55444((int)var3.w(), (int)var3.h(), (int)var3.x(), (int)var3.y());
         }
      }
   }

   private void restore() {
      if (this.placed) {
         for (TitleGarden.Saved var2 : this.saved) {
            var2.restore();
         }
      }

      this.emotes.stop();
      this.placed = false;
      this.last = 0L;
      Arrays.fill(this.blends, 0.0);
   }

   public static void remove(class_442 var0) {
      Storm.reset();
      if (current != null && current.screen == var0) {
         TitleGarden var1 = current;
         current = null;
         var1.restore();
      }
   }

   private static void fallback(Throwable var0) {
      failed = true;
      if (current != null) {
         try {
            remove(current.screen);
         } catch (LinkageError | RuntimeException var2) {
         }
      }

      System.err.println("[JJTH] Using the regular title screen. " + var0);
   }

   public static boolean render(class_442 var0, class_332 var1, int var2, int var3) {
      if (!failed && var0.field_22789 > 0 && var0.field_22790 > 0) {
         try {
            if (current == null
               || current.screen != var0
               || current.w != var0.field_22789
               || current.h != var0.field_22790
               || current.ready && !var0.method_25396().contains(current.actions[0])) {
               if (current != null) {
                  remove(current.screen);
               }

               current = new TitleGarden(var0);
            }

            if (!original && current.ready) {
               if (!current.placed) {
                  current.arrange();
               }

               current.paint(var1, var2, var3, false);
               return true;
            } else {
               return false;
            }
         } catch (LinkageError | RuntimeException var5) {
            fallback(var5);
            return false;
         }
      } else {
         return false;
      }
   }

   public static void overlay(class_442 var0, class_332 var1, int var2, int var3) {
      if (original && !failed && current != null && current.screen == var0 && current.ready) {
         try {
            current.paint(var1, var2, var3, true);
         } catch (LinkageError | RuntimeException var5) {
            fallback(var5);
         }
      }
   }

   public static boolean click(class_442 var0, class_11909 var1, boolean var2) {
      TitleGarden var3 = current;
      if (var3 != null && var3.screen == var0 && var3.ready && var1.method_74245() == 0) {
         if (!original && var3.placed) {
            int var4 = Seasons.hit(var3.emotes, var1.comp_4798(), var1.comp_4799(), var3.w, var3.h);
            if (var3.emotes.open || var4 >= 0) {
               if (var3.emotes.open && var4 >= 0 && var4 < 8) {
                  paused = false;
               }

               Seasons.act(var3.emotes, var4);
               return true;
            }
         }

         int var6 = Garden.hover((int)Math.floor(var1.comp_4798()), (int)Math.floor(var1.comp_4799()), var3.w, var3.h);
         if (var6 == 6) {
            var3.restore();
            original = !original;
            if (!original) {
               var3.arrange();
            }

            return true;
         } else if (original || !var3.placed) {
            return false;
         } else if (var6 == 5) {
            paused = !paused;
            var3.last = 0L;
            return true;
         } else {
            if (var6 >= 0) {
               class_339 var5 = var3.actions[var6];
               if (var5 != null && var5.field_22763 && var5.field_22764) {
                  var5.method_25402(var1, var2);
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private void paint(class_332 var1, int var2, int var3, boolean var4) {
      this.graphics = var1;

      try {
         long var5 = System.nanoTime();
         double var7 = this.last == 0L ? 0.0 : Math.max(0.0, Math.min(0.1, (var5 - this.last) * 1.0E-9));
         this.last = var5;
         int var9 = Garden.hover(var2, var3, this.w, this.h);
         if (var4) {
            new Garden(this, this.w, this.h, clock).menu(var9, this.blends, paused, 0, true);
         } else {
            if (this.emotes.open) {
               var9 = -1;
            }

            if (!paused || this.emotes.open) {
               clock = (clock + var7) % 12.0;
               this.emotes.advance(var7);
            }

            this.emotes.hot = Seasons.hit(this.emotes, var2, var3, this.w, this.h);
            if (this.skins != null) {
               try {
                  class_8685 var10 = this.skins.get();
                  if (var10 != null && var10.comp_1626() != null) {
                     class_2960 var11 = var10.comp_1626().comp_3627();
                     if (var11 != null) {
                        this.textures[2] = var11;
                        this.slim = var10.comp_1629() == class_7920.field_41122;
                     }
                  }
               } catch (LinkageError | RuntimeException var20) {
                  this.skins = null;
               }
            }

            int var22 = 0;

            for (int var24 = 0; var24 < 5; var24++) {
               class_339 var12 = this.actions[var24];
               boolean var13 = var12 != null && var12.field_22763 && var12.field_22764;
               if (!var13) {
                  var22 |= 1 << var24;
               }

               boolean var14 = var13 && !this.emotes.open && (var9 == var24 || var9 < 0 && var12.method_25370());
               double var15 = var7 * 6.2;
               this.blends[var24] = var14 ? Math.min(1.0, this.blends[var24] + var15) : Math.max(0.0, this.blends[var24] - var15);
            }

            Garden var25 = new Garden(this, this.w, this.h, clock);
            var25.controls = this.emotes;
            var25.draw(this.name, this.slim, var9, this.blends, paused, var22);
         }

         String var23 = var9 == 6
            ? (var4 ? null : null)
            : (var4 ? null : (var9 == 5 ? (paused ? null : null) : (var9 == 2 && this.actions[2] == null ? "Realms unavailable" : null)));
         if (var23 != null) {
            class_327 var26 = class_310.method_1551().field_1772;
            Garden.Rect var27 = Garden.button(var9, this.w, this.h);
            int var28 = (int)(var27.y() + var27.h() + 5.0);
            int var29 = Math.max(6, Math.min(this.w - var26.method_1727(var23) - 12, (int)var27.x()));
            var1.method_25294(var29 - 4, var28 - 3, var29 + var26.method_1727(var23) + 4, var28 + 11, -233757392);
            var1.method_51433(var26, var23, var29, var28, -4398, true);
         }
      } finally {
         this.graphics = null;
      }
   }

   @Override
   public void quad(
      int var1, int var2, int var3, int var4, int var5, double var6, double var8, double var10, double var12, double var14, double var16, int var18
   ) {
      sprite(
         this.graphics,
         this.affine,
         this.textures[var1],
         this.widths[var1],
         this.heights[var1],
         var2,
         var3,
         var4,
         var5,
         var6,
         var8,
         var10,
         var12,
         var14,
         var16,
         var18
      );
   }

   static void sprite(
      class_332 var0,
      Matrix3x2f var1,
      class_2960 var2,
      int var3,
      int var4,
      int var5,
      int var6,
      int var7,
      int var8,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      int var21
   ) {
      Matrix3x2fStack var22 = var0.method_51448();
      var1.m00 = (float)(var13 * 0.01);
      var1.m01 = (float)(var15 * 0.01);
      var1.m10 = (float)(var17 * 0.01);
      var1.m11 = (float)(var19 * 0.01);
      var1.m20 = (float)var9;
      var1.m21 = (float)var11;
      var22.pushMatrix();

      try {
         var22.mul(var1);
         var0.method_25293(class_10799.field_56883, var2, 0, 0, var5, var6, 100, 100, var7, var8, var3, var4, var21);
      } finally {
         var22.popMatrix();
      }
   }

   @Override
   public class_332 context() {
      return this.graphics;
   }

   private record Saved(class_339 widget, int x, int y, int width, int height, boolean visible, int slot) {
      Saved(class_339 var1, int var2) {
         this(var1, var1.method_46426(), var1.method_46427(), var1.method_25368(), var1.method_25364(), var1.field_22764, var2);
      }

      void restore() {
         if (this.slot >= 0) {
            this.widget.method_55444(this.width, this.height, this.x, this.y);
         }

         this.widget.field_22764 = this.visible;
      }
   }
}
