package dev.forzatzy.aurora;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

final class LiveLayout {
   static Wardrobe active;
   static boolean manual;
   static boolean top;
   static boolean items;
   static boolean loaded;
   static boolean drag;
   static boolean moved;
   static int mode = 2;
   static int sw;
   static int sh;
   static int left;
   static int bar;
   static int ix;
   static int iy;
   static int iw;
   static int ih;
   static int mouseX;
   static int mouseY;
   static double cx;
   static double cy;
   static double grabX;
   static double grabY;
   static String warning = "";
   static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);
   static long sample = Long.MIN_VALUE;
   static final String[] values = new String[]{"", "", ""};
   static final int[] order = new int[]{2, 1, 0};
   static final int[] ids = new int[]{12, 27, 16};
   static final int PAPER = -525313;
   static final int AQUA = -8592388;
   static final List<LiveLayout.Key> buttons = new ArrayList<>();
   static long pop;
   static boolean handling;
   static boolean migrated;

   static void bind() {
      for (int var0 = 0; var0 < 3; var0++) {
         int var1 = ids[var0];
         Widgets.Slot var2 = Widgets.slots[var1];

         try {
            if (var2 != null && !(var2 instanceof LiveLayout.Stat) && var2.enabled()) {
               var2.set(false);
               new LiveLayout.Stat(var0).set(true);
            }
         } catch (RuntimeException | LinkageError var4) {
            continue;
         }

         Widgets.slots[var1] = new LiveLayout.Stat(var0);
      }
   }

   static boolean editCard(int var0) {
      if (var0 != 12 && var0 != 16 && var0 != 27) {
         return false;
      } else {
         edit();
         return true;
      }
   }

   static Path path() {
      return Coins.dir().resolve("counter-position.properties");
   }

   static void load() {
      ItemScales.load();
      if (!loaded) {
         loaded = true;
         cx = ItemScales.place % 2 == 0 ? 0.0 : 1.0;
         cy = ItemScales.place < 2 ? 0.0 : 1.0;
         if (!ItemScales.on[2]) {
            cx = 0.5;
            cy = 0.58;
         }

         try {
            if (!Files.isRegularFile(path())) {
               return;
            }

            Properties var0 = new Properties();

            try (InputStream var1 = Files.newInputStream(path())) {
               var0.load(var1);
            }

            double var8 = Double.parseDouble(var0.getProperty("x", ""));
            double var3 = Double.parseDouble(var0.getProperty("y", ""));
            if (Double.isFinite(var8) && Double.isFinite(var3)) {
               cx = Math.clamp(var8, 0.0, 1.0);
               cy = Math.clamp(var3, 0.0, 1.0);
            }
         } catch (IllegalArgumentException | IOException var7) {
         }
      }
   }

   static void place(double var0, double var2) {
      load();
      cx = Math.clamp(var0, 0.0, 1.0);
      cy = Math.clamp(var2, 0.0, 1.0);
      ItemScales.on[2] = true;
      savePosition();
      ItemScales.save();
   }

   static void savePosition() {
      Path var0 = null;

      try {
         Path var1 = Files.createDirectories(path().getParent());
         var0 = Files.createTempFile(var1, "totem-", ".tmp");
         Files.writeString(var0, "x=" + cx + "\ny=" + cy + "\n");

         try {
            Files.move(var0, path(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var12) {
            Files.move(var0, path(), StandardCopyOption.REPLACE_EXISTING);
         }

         warning = "";
      } catch (RuntimeException | IOException var13) {
         warning = "Could not save the counter position";
      } finally {
         if (var0 != null) {
            try {
               Files.deleteIfExists(var0);
            } catch (IOException var11) {
            }
         }
      }
   }

   static void stats(class_332 var0, class_310 var1) {
      if (var1.field_1724 != null) {
         long var2 = System.nanoTime() / 200000000L;
         if (var2 != sample) {
            sample = var2;
            int var4 = Stats.readLatency(var1);
            values[2] = "FPS " + Math.max(0, var1.method_47599());
            values[1] = "PING " + (var4 < 0 ? "--" : var4) + " ms";
            values[0] = LocalTime.now().format(CLOCK);
         }

         class_327 var11 = var1.field_1772;
         int var5 = -13;

         for (int var9 : order) {
            if (Prefs.hud[var9]) {
               var5 += var11.method_1727(values[var9]) + 13;
            }
         }

         int var12 = (var0.method_51421() - var5) / 2;

         for (int var10 : order) {
            if (Prefs.hud[var10]) {
               var0.method_51433(var11, values[var10], var12, 6, -525313, true);
               var12 += var11.method_1727(values[var10]) + 13;
            }
         }
      }
   }

   static void counter(class_332 var0, class_310 var1) {
      load();
      if (!migrated && active == null) {
         try {
            if (Widgets.shows(12) || Widgets.shows(16) || Widgets.shows(27)) {
               migrated = true;
               Widgets.open();
            }
         } catch (RuntimeException | LinkageError var10) {
            migrated = true;
         }
      }

      stats(var0, var1);
      if (var1.field_1724 != null && (ItemScales.on[2] || active != null && (!items || mode == 2))) {
         int var2 = var0.method_51421();
         int var3 = var0.method_51443();
         String var4 = Integer.toString(ItemScales.count(var1.field_1724.method_31548()));
         float var5 = ItemScales.scale[2] / 100.0F;
         iw = Math.round((18 + var1.field_1772.method_1727(var4)) * var5);
         ih = Math.round(16.0F * var5);
         ix = Math.clamp(Math.round(cx * var2 - iw * 0.5), 3, Math.max(3, var2 - iw - 3));
         iy = Math.clamp(Math.round(cy * var3 - ih * 0.5), 3, Math.max(3, var3 - ih - 3));
         ItemScales.transform(var0, ix, iy, var5, var5);

         try {
            var0.method_51427(class_1802.field_8288.method_7854(), 0, 0);
            var0.method_51433(var1.field_1772, var4, 18, 4, -5980, true);
         } finally {
            var0.method_51448().popMatrix();
         }
      }
   }

   static void edit() {
      open(false);
   }

   static void open(boolean var0) {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1755 instanceof Wardrobe var2 && var2.tab == 8) {
         if (var1.field_1724 != null && var1.field_1687 != null) {
            load();
            ItemPage.exit();
            active = var2;
            items = var0;
            pop = System.nanoTime();
            manual = false;
            top = false;
            mode = var0 ? ItemInspector.selection : 2;
            drag = false;
            buttons.clear();
            var2.p.dirty = true;
         } else {
            Widgets.message = "Join a world to edit your HUD.";
         }
      }
   }

   static void done() {
      finishDrag();
      if (active != null) {
         active.p.dirty = true;
         active = null;
      }

      buttons.clear();
      Widgets.count();
   }

   static void removed(Wardrobe var0) {
      if (active == var0) {
         done();
      }
   }

   static boolean contains(double var0, double var2) {
      return (!items || mode == 2) && var0 >= ix - 4 && var0 < ix + iw + 4 && var2 >= iy - 4 && var2 < iy + ih + 4;
   }

   static void text(class_332 var0, String var1, int var2, int var3, int var4) {
      class_327 var5 = class_310.method_1551().field_1772;
      var0.method_51433(var5, var1, var2 - var5.method_1727(var1) / 2, var3, var4, true);
   }

   static void outline(class_332 var0, int var1, int var2, int var3, int var4, int var5) {
      var0.method_25294(var1, var2, var1 + var3, var2 + 1, var5);
      var0.method_25294(var1, var2 + var4 - 1, var1 + var3, var2 + var4, var5);
      var0.method_25294(var1, var2 + 1, var1 + 1, var2 + var4 - 1, var5);
      var0.method_25294(var1 + var3 - 1, var2 + 1, var1 + var3, var2 + var4 - 1, var5);
   }

   static void button(class_332 var0, int var1, int var2, int var3, String var4, boolean var5, Runnable var6) {
      LiveLayout.Key var7 = new LiveLayout.Key(left + var1, bar + var2, var3, 14, var6);
      buttons.add(var7);
      boolean var8 = var7.hit(mouseX, mouseY);
      int var9 = var8 ? -12414 : (var5 ? -8592388 : -525313);
      text(var0, var4, var7.x + var3 / 2, var7.y + 3, var9);
      if (var8 || var5) {
         var0.method_25294(var7.x + 4, var7.y + 13, var7.x + var3 - 4, var7.y + 14, var9);
      }
   }

   static void resize(int var0) {
      ItemScales.scale[mode] = Math.clamp((long)ItemScales.scale[mode] + var0, ItemScales.MIN[mode], ItemScales.MAX[mode]);
      ItemScales.on[mode] = true;
      ItemScales.save();
      pop = System.nanoTime();
   }

   static void toolbar(class_332 var0) {
      if (!manual) {
         top = (!items || mode == 2) && ix + iw >= sw / 2 - 150 && ix <= sw / 2 + 150 && iy + ih >= sh - 110 && iy < sh - 40;
      }

      left = sw / 2 - 150;
      bar = top ? 22 : sh - 105;
      ItemTools.brand(var0, left + 1, bar);
      button(var0, 256, 0, 44, "Done", false, LiveLayout::done);
      if (!items) {
         button(var0, 110, 0, 64, "HUD", true, () -> {});
         button(var0, 182, 0, 70, "Advanced", false, () -> {
            done();
            LiveHud.edit(-1);
         });

         for (int var1 = 0; var1 < 3; var1++) {
            int var2 = order[var1];
            button(var0, var1 * 68, 21, 65, Prefs.displays[var2], Prefs.hud[var2], () -> new LiveLayout.Stat(var2).set(!Prefs.hud[var2]));
         }

         button(var0, 204, 21, 96, "Center totem", false, () -> place(0.5, 0.5));
         text(var0, "Drag to move   /   Tab to switch sides", sw / 2, bar + 43, -525313);
      } else {
         class_1799 var9 = ItemTools.icon(mode);
         if (var9 != null) {
            var0.method_51427(var9, left + 109, bar - 1);
         }

         text(var0, ItemInspector.labels[mode], left + 189, bar + 3, -8592388);
         button(var0, 0, 21, 44, ItemScales.on[mode] ? "On" : "Off", ItemScales.on[mode], () -> {
            ItemScales.on[mode] = !ItemScales.on[mode];
            ItemScales.save();
            pop = System.nanoTime();
         });
         button(var0, 48, 21, 24, "-", false, () -> resize(-5));
         text(var0, ItemScales.scale[mode] + "%", left + 98, bar + 24, -525313);
         button(var0, 124, 21, 24, "+", false, () -> resize(5));
         button(var0, 152, 21, 49, "Reset", false, () -> resize(ItemScales.DEFAULT[mode] - ItemScales.scale[mode]));
         String var11 = "Scroll to resize   /   Tab to move controls";
         if (mode == 2) {
            button(var0, 210, 21, 90, "Center", false, () -> place(0.5, 0.5));
            var11 = "Drag counter to move   /   Scroll to resize";
         } else if (mode == 3) {
            button(var0, 205, 21, 95, ItemScales.all ? "All items" : "Selected only", ItemScales.all, () -> {
               ItemScales.all = !ItemScales.all;
               ItemScales.on[3] = true;
               ItemScales.save();
            });
            button(var0, 95, 40, 110, "Select items", false, () -> {
               Panel var0x = active.p;
               done();
               ItemPage.owner = var0x;
               ItemPage.choose();
               var0x.dirty = true;
            });
            var11 = "";
         } else if (mode == 0) {
            button(var0, 210, 21, 90, "Test pop", false, () -> pop = System.nanoTime());
            double var3 = (System.nanoTime() - pop) * 1.0E-9;
            if (var3 < 1.35 && var9 != null) {
               float var5 = (float)(
                  Math.min(sw, sh)
                     * 0.28
                     / 16.0
                     * (ItemScales.on[0] ? ItemScales.scale[0] * 0.01 : 1.0)
                     * Math.min(1.0, Math.min(var3 * 5.0, (1.35 - var3) * 4.0))
               );
               ItemScales.transform(var0, sw / 2.0F - 8.0F * var5, sh / 2.0F - 8.0F * var5, var5, var5);

               try {
                  var0.method_51427(var9, 0, 0);
               } finally {
                  var0.method_51448().popMatrix();
               }
            }
         } else {
            text(var0, "Scroll to resize", left + 252, bar + 24, -8592388);
         }

         if (mode == 1) {
            var11 = "Hold a totem to see the change";
         }

         if (mode == 4) {
            var11 = "Hold an item other than a totem";
         }

         if (!var11.isEmpty()) {
            text(var0, var11, sw / 2, bar + 43, -525313);
         }
      }

      String var10 = warning.isEmpty() ? ItemScales.warning : warning;
      if (!var10.isEmpty()) {
         text(var0, var10, sw / 2, bar - 13, -19576);
      }
   }

   static boolean background(Wardrobe var0, class_332 var1, int var2, int var3, float var4) {
      return var0 == active;
   }

   static boolean draw(Wardrobe var0, class_332 var1, int var2, int var3, float var4) {
      if (active != var0) {
         return false;
      } else {
         class_310 var5 = class_310.method_1551();
         if (var5.field_1724 != null && var5.field_1687 != null) {
            mouseX = var2;
            mouseY = var3;
            sw = var1.method_51421();
            sh = var1.method_51443();
            buttons.clear();
            if (drag) {
               if (cx == 0.5) {
                  var1.method_25294(sw / 2, 0, sw / 2 + 1, sh, -2002982913);
               }

               if (cy == 0.5) {
                  var1.method_25294(0, sh / 2, sw, sh / 2 + 1, -2002982913);
               }
            }

            if (!items) {
               try {
                  Handles.paint(var1, sw, sh, var2, var3);
               } catch (RuntimeException | LinkageError var7) {
               }
            }

            counter(var1, var5);
            if (!items || mode == 2) {
               int var6 = !drag && !contains(var2, var3) ? (ItemScales.on[2] ? -1700091222 : -1056978811) : -8592388;
               outline(var1, ix - 3, iy - 3, iw + 6, ih + 6, var6);
               if (!ItemScales.on[2] && !drag) {
                  text(var1, "Preview", Math.clamp((long)ix + iw / 2, 26, Math.max(26, sw - 26)), iy > 27 ? iy - 14 : iy + ih + 6, -8294);
               }
            }

            if (!drag && !handling) {
               toolbar(var1);
            }

            return true;
         } else {
            done();
            return false;
         }
      }
   }

   static boolean click(Wardrobe var0, class_11909 var1, boolean var2) {
      if (active != var0) {
         return false;
      } else {
         double var3 = var1.comp_4798();
         double var5 = var1.comp_4799();
         if (var1.method_74245() != 0) {
            return true;
         } else {
            if (!contains(var3, var5)) {
               for (LiveLayout.Key var8 : buttons) {
                  if (var8.hit(var3, var5)) {
                     var8.run.run();
                     return true;
                  }
               }
            }

            if (contains(var3, var5)) {
               grabX = var3 - ix - iw * 0.5;
               grabY = var5 - iy - ih * 0.5;
               drag = true;
               moved = false;
               mode = 2;
               items = true;
               if (!ItemScales.on[2]) {
                  ItemScales.on[2] = true;
                  ItemScales.save();
               }
            } else if (!items) {
               try {
                  handling = Handles.pick(var3, var5);
               } catch (RuntimeException | LinkageError var9) {
               }
            }

            return true;
         }
      }
   }

   static boolean move(Wardrobe var0, class_11909 var1, double var2, double var4) {
      if (active != var0) {
         return false;
      } else {
         if (drag) {
            double var6 = var1.comp_4798() - grabX;
            double var8 = var1.comp_4799() - grabY;
            cx = Math.abs(var6 - sw * 0.5) < 4.0 ? 0.5 : Math.clamp(var6 / sw, 0.0, 1.0);
            cy = Math.abs(var8 - sh * 0.5) < 4.0 ? 0.5 : Math.clamp(var8 / sh, 0.0, 1.0);
            moved = true;
         } else if (handling) {
            try {
               Handles.drag(var1.comp_4798(), var1.comp_4799());
            } catch (RuntimeException | LinkageError var10) {
            }
         }

         return true;
      }
   }

   static void finishDrag() {
      if (drag && moved) {
         savePosition();
      }

      moved = false;
      drag = false;
      if (handling) {
         try {
            Handles.release();
         } catch (RuntimeException | LinkageError var4) {
         } finally {
            handling = false;
         }
      }
   }

   static boolean up(Wardrobe var0, class_11909 var1) {
      if (active != var0) {
         return false;
      } else {
         finishDrag();
         return true;
      }
   }

   static boolean scroll(Wardrobe var0, double var1, double var3, double var5, double var7) {
      if (active != var0) {
         return false;
      } else {
         if (contains(var1, var3)) {
            mode = 2;
            items = true;
            resize(var7 > 0.0 ? 5 : -5);
         } else if (items && var7 != 0.0) {
            resize(var7 > 0.0 ? 5 : -5);
         }

         return true;
      }
   }

   static boolean key(Wardrobe var0, class_11908 var1) {
      if (active != var0) {
         return false;
      } else {
         switch (var1.comp_4795()) {
            case 67:
               if (!items || mode == 2) {
                  place(0.5, 0.5);
               }
               break;
            case 256:
               done();
               break;
            case 258:
               manual = true;
               top = !top;
         }

         return true;
      }
   }

   record Key(int x, int y, int width, int height, Runnable run) {
      boolean hit(double var1, double var3) {
         return var1 >= this.x && var1 < this.x + this.width && var3 >= this.y && var3 < this.y + this.height;
      }
   }

   record Stat(int n) implements Widgets.Slot {
      @Override
      public boolean enabled() {
         return Prefs.hud[this.n];
      }

      @Override
      public int instances() {
         return this.enabled() ? 1 : 0;
      }

      @Override
      public void set(boolean var1) {
         Prefs.hud[this.n] = var1;
         if (Prefs.file != null) {
            Prefs.save();
         }
      }
   }
}
