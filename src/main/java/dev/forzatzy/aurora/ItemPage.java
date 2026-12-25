package dev.forzatzy.aurora;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_7923;

final class ItemPage {
   private static final int FG = 15661567;
   private static final int MID = 11718112;
   private static final int CYAN = 8449279;
   private static final String[] names = new String[]{"Small totem pop", "Held totem", "Totem counter", "Dropped items"};
   private static final String[] hints = new String[]{"Revival animation", "First-person view", "Inventory and offhand", "Only changes how drops look"};
   private static final String[] corners = new String[]{"Top left", "Top right", "Bottom left", "Bottom right"};
   static final List<ItemPage.Entry> items = new ArrayList<>();
   private static final List<ItemPage.Entry> visible = new ArrayList<>();
   static final List<ItemPage.Icon> icons = new ArrayList<>();
   static int screen;
   private static int page;
   private static int pages = 1;
   private static boolean only;
   private static String query = "";
   static Panel owner;

   static void exit() {
      screen = 0;
      owner = null;
      icons.clear();
   }

   static boolean showing(Wardrobe var0) {
      return screen != 0 && var0.tab == 8 && var0.p == owner;
   }

   static void soundButton(Panel var0) {
      ItemScales.load();
      if (!Extras.wheel && Extras.editing < 0) {
         var0.button(188, 659, 144, 37, ItemScales.sound ? "V3 sound on" : "V3 sound off", false, () -> {
            ItemScales.sound = !ItemScales.sound;
            if (!ItemScales.sound) {
               Moves.silence();
            }

            ItemScales.save();
         });
         var0.center("Choose an emote, then close to play.", 562, 677, 15, 11718112, false, 429);
      }
   }

   static void header(Panel var0) {
      ItemInspector.header(var0);
   }

   static boolean draw(Panel var0) {
      if (screen != 0 && owner == var0) {
         icons.clear();
         if (screen == 1) {
            settings(var0);
         } else {
            picker(var0);
         }

         return true;
      } else {
         return false;
      }
   }

   static void settings(Panel var0) {
      ItemInspector.settings(var0);
   }

   static void index() {
      if (items.isEmpty()) {
         for (class_1792 var1 : class_7923.field_41178) {
            String var2 = ItemScales.id(var1);
            if (!var2.equals("minecraft:air")) {
               try {
                  class_1799 var3 = var1.method_7854();
                  if (!var3.method_7960()) {
                     String var4 = var3.method_7964().getString();
                     items.add(new ItemPage.Entry(var2, var4, (var4 + " " + var2.replace('_', ' ') + " " + var2).toLowerCase(Locale.ROOT), var3));
                  }
               } catch (RuntimeException var5) {
               }
            }
         }

         items.sort(Comparator.comparing(ItemPage.Entry::name, String.CASE_INSENSITIVE_ORDER).thenComparing(ItemPage.Entry::id));
      }
   }

   static void turn(int var0) {
      page = Math.clamp((long)(page + var0), 0, pages - 1);
   }

   static void picker(Panel var0) {
      var0.text("Dropped items", 188, 141, 24, 15661567, true);
      var0.text(ItemScales.all ? "All items" : ItemScales.chosen.size() + " selected", 408, 142, 17, 8449279, true);
      var0.button(626, 122, 169, 38, "Scale all", ItemScales.all, () -> {
         ItemScales.all = !ItemScales.all;
         ItemScales.on[3] = true;
         ItemScales.save();
      });
      var0.button(808, 122, 162, 38, "Clear", false, () -> {
         ItemScales.chosen.clear();
         ItemScales.all = false;
         only = false;
         page = 0;
         ItemScales.save();
      });
      var0.button(983, 122, 201, 38, "Done", true, () -> screen = 1);
      var0.box(188, 177, 660, 51, 11, 1849165);
      var0.label(query.isEmpty() ? "Type to search by item name or ID" : query + "|", 206, 203, 18, query.isEmpty() ? 11718112 : 15661567, false, 0, 520);
      var0.button(738, 185, 101, 34, "Reset", false, () -> {
         query = "";
         page = 0;
      });
      var0.button(862, 180, 322, 44, only ? "Show all items" : "Show selected", only, () -> {
         only = !only;
         page = 0;
      });
      visible.clear();

      for (ItemPage.Entry var2 : items) {
         if ((!only || ItemScales.all || ItemScales.chosen.contains(var2.id)) && var2.match.contains(query.toLowerCase(Locale.ROOT))) {
            visible.add(var2);
         }
      }

      pages = Math.max(1, (visible.size() + 19) / 20);
      turn(0);
      if (visible.isEmpty()) {
         var0.center(only ? "No selected items match." : "No matching items.", 683, 413, 21, 11718112, true, 800);
      }

      String var8 = null;

      for (int var9 = 0; var9 < 20 && page * 20 + var9 < visible.size(); var9++) {
         ItemPage.Entry var3 = visible.get(page * 20 + var9);
         int var4 = 188 + var9 % 4 * 252;
         int var5 = 241 + var9 / 4 * 75;
         boolean var6 = ItemScales.all || ItemScales.chosen.contains(var3.id);
         boolean var7 = var0.zone(var4, var5, 239, 65, () -> {
            if (ItemScales.all) {
               ItemScales.all = false;
               ItemScales.chosen.clear();
               ItemScales.chosen.add(var3.id);
            } else if (!ItemScales.chosen.remove(var3.id)) {
               ItemScales.chosen.add(var3.id);
            }

            ItemScales.on[3] = true;
            ItemScales.save();
         });
         if (var7) {
            var8 = var3.id;
         }

         var0.box(var4, var5, 239, 65, 11, var6 ? 7460845 : (var7 ? 3694717 : 2375510));
         var0.box(var4 + 2, var5 + 2, 235, 61, 10, var6 ? 1329241 : (var7 ? 2309974 : 1321534));
         icons.add(new ItemPage.Icon(var3.stack, var4 + 10, var5 + 13, 40));
         var0.label(var3.name, var4 + 59, var5 + 32, 16, var6 ? 8449279 : 15661567, true, 0, 154);
         if (var6) {
            var0.dot(var4 + 222, var5 + 32, 5, 8449279);
         }
      }

      var0.label(
         var8 != null ? var8 : (ItemScales.all ? "Click an item to scale only that item." : "Select one or more items to scale."),
         188,
         654,
         16,
         11718112,
         false,
         0,
         530
      );
      var0.button(753, 634, 133, 40, "Previous", false, () -> turn(-1));
      var0.center(page + 1 + " / " + pages, 969, 654, 17, 15661567, true, 130);
      var0.button(1052, 634, 132, 40, "Next", false, () -> turn(1));
   }

   static void paint(Panel var0, class_332 var1, int var2, int var3, int var4, int var5) {
      if (var0 == owner && true) {
         for (ItemPage.Icon var7 : icons) {
            float var8 = var4 / 1220.0F;
            float var9 = var5 / 804.0F;
            ItemScales.transform(var1, var2 + var7.x * var8, var3 + var7.y * var9, var8 * var7.size / 16.0F, var9 * var7.size / 16.0F);

            try {
               var1.method_51427(var7.stack, 0, 0);
            } finally {
               var1.method_51448().popMatrix();
            }
         }
      }
   }

   static boolean scroll(Wardrobe var0, double var1) {
      if (!showing(var0)) {
         return false;
      } else {
         if (screen == 2 && var1 != 0.0) {
            turn(var1 > 0.0 ? -1 : 1);
            var0.p.dirty = true;
         }

         return true;
      }
   }

   static boolean keyboard(Wardrobe var0, int var1) {
      if (!showing(var0)) {
         return false;
      } else {
         var0.p.dirty = true;
         if (var1 == 256) {
            if (screen == 2) {
               screen = 1;
            } else {
               exit();
            }

            return true;
         } else if (screen != 2) {
            return false;
         } else {
            if (var1 == 259 && !query.isEmpty()) {
               query = query.substring(0, query.offsetByCodePoints(query.length(), -1));
               page = 0;
            }

            if (var1 == 266 || var1 == 263) {
               turn(-1);
            }

            if (var1 == 267 || var1 == 262) {
               turn(1);
            }

            if (var1 == 257) {
               screen = 1;
            }

            return true;
         }
      }
   }

   static boolean type(Wardrobe var0, int var1) {
      if (showing(var0) && screen == 2) {
         if (Character.isValidCodePoint(var1) && !Character.isISOControl(var1) && query.length() < 48) {
            query = query + Character.toString(var1);
            page = 0;
            var0.p.dirty = true;
         }

         return true;
      } else {
         return false;
      }
   }

   static void choose() {
      screen = 2;
      page = 0;
      only = false;
      query = "";
      index();
   }

   record Entry(String id, String name, String match, class_1799 stack) {
   }

   record Icon(class_1799 stack, int x, int y, int size) {
   }
}
