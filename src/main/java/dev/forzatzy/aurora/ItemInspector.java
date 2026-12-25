package dev.forzatzy.aurora;

import java.awt.Color;
import java.util.ArrayList;
import java.util.function.IntConsumer;
import net.minecraft.class_1799;

final class ItemInspector {
   static int selection;
   static final String[] labels = new String[]{"Totem Pop", "Held Totem", "Totem Counter", "Dropped Items", "Scale Item in Hand"};

   static void header(Panel var0) {
   }

   static void profiles(Panel var0, int var1, int var2, int var3, String[] var4, int var5, IntConsumer var6) {
      if (ItemPage.screen == 0) {
         var0.segment(var1, var2, var3, var4, var5, var6);
      }
   }

   static void settings(Panel var0) {
      ItemPage.exit();
      selection = 3;
      LiveLayout.open(true);
      var0.dirty = true;
   }

   static void scroll(int var0) {
      HudShelf.row = Math.clamp((long)HudShelf.row + var0, 0, Math.max(0, HudShelf.rows - 2));
   }

   static void draw(Panel var0) {
      if (!ItemPage.draw(var0)) {
         Hud.load();
         ItemScales.load();
         if (Widgets.loaded == 0L) {
            HudShelf.open();
         }

         if (Widgets.available == 0 && System.nanoTime() - Widgets.loaded > 5000000000L) {
            Widgets.open();
         }

         ItemPage.owner = var0;
         ItemPage.screen = 0;
         ItemPage.icons.clear();
         var0.text("JJTH HUD", 188, 141, 24, 15858431, true);
         var0.text(Widgets.enabled + " widgets enabled", 338, 143, 16, 11848674, false);
         var0.button(1014, 122, 173, 38, "Edit HUD", true, LiveHud::edit);

         for (int var1 = 0; var1 < 5; var1++) {
            int var3 = 188 + var1 * 202;
            boolean var4 = ItemScales.on[var1];
            final int index=var1;
            boolean var5 = var0.zone(var3, 177, 190, 117, () -> {
               selection = index;
               LiveLayout.open(true);
               var0.dirty = true;
            });
            Closet.choice(var0, var3, 177, 190, 117, var4, var5);
            class_1799 var6 = ItemTools.icon(var1);
            if (var6 != null) {
               ItemPage.icons.add(new ItemPage.Icon(var6, var3 + 74, 187, 42));
            }

            var0.center(labels[var1], var3 + 95, 248, 16, var5 ? 8775679 : 15858431, true, 182);
            var0.dot(var3 + 63, 273, 4, var4 ? 8055495 : 5796490);
            var0.center(var4 ? ItemScales.scale[var1] + "%" : "Off", var3 + 103, 273, 15, 11848674, false, 76);
         }

         ArrayList var7 = new ArrayList();

         for (int var2 = 0; var2 < Widgets.n; var2++) {
            if (HudShelf.filter == 0 || (HudShelf.filter == 1 ? Widgets.active[var2] : HudShelf.favoriteOf(var2))) {
               var7.add(var2);
            }
         }

         int var8 = var7.size();
         HudShelf.rows = (var8 + 3) / 4;
         scroll(0);
         int var9 = HudShelf.row * 4;
         int var10 = Math.min(var8, var9 + 8);

         for (int var11 = 0; var11 < var10 - var9; var11++) {
            HudShelf.card(var0, (Integer)var7.get(var9 + var11), 188 + var11 % 4 * 248, 312 + var11 / 4 * 154);
         }

         if (var8 == 0) {
            var0.center("No matching widgets", 688, 450, 19, 11848674, false, 600);
         }

         if (var8 > 8) {
            int var12 = 582 / HudShelf.rows;
            var0.g.setColor(new Color(2505037));
            var0.g.fillRoundRect(1180, 312, 6, 291, 6, 6);
            var0.g.setColor(new Color(8237252));
            var0.g.fillRoundRect(1180, 312 + (291 - var12) * HudShelf.row / (HudShelf.rows - 2), 6, var12, 6, 6);
         }

         var0.text(var8 == 0 ? "0 widgets" : var9 + 1 + " – " + var10 + " / " + var8, 188, 667, 16, 11848674, true);
         if (!Widgets.message.isEmpty()) {
            var0.center(Widgets.message, 610, 667, 15, 16765846, false, 530);
         }

         var0.button(919, 646, 128, 40, "Previous", false, () -> {
            scroll(-2);
            var0.dirty = true;
         });
         var0.button(1060, 646, 128, 40, "Next", false, () -> {
            scroll(2);
            var0.dirty = true;
         });
      }
   }
}
