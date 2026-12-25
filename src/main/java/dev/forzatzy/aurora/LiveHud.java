package dev.forzatzy.aurora;

import net.minecraft.class_310;
import org.polyfrost.oneconfig.api.hud.v1.HudManager;

final class LiveHud {
   static void edit() {
      LiveLayout.edit();
   }

   static void edit(int var0) {
      if (!LiveLayout.editCard(var0)) {
         class_310 var1 = class_310.method_1551();
         if (var1.field_1687 != null && var1.field_1724 != null) {
            if (var1.field_1755 instanceof Wardrobe var2 && var2.tab == 8 && Pvp.gallery) {
               if (Widgets.available == 0) {
                  Widgets.open();
               }

               if (Widgets.available != 0) {
                  if (Widgets.enabled == 0) {
                     Widgets.message = "Enable a HUD first, then choose Edit HUD.";
                  } else {
                     Pvp.release();
                     Widgets.message = "";

                     try {
                        HudManager.pendingAdd = null;
                        HudManager.pendingSelection = null;
                        if (var0 >= 0 && var0 < Widgets.n && Widgets.slots[var0] instanceof EvergreenBridge var8) {
                           for (org.polyfrost.oneconfig.api.hud.v1.Hud var5 : var8.placed()) {
                              if (var5.getHudEnabled()) {
                                 HudManager.pendingSelection = var5;
                                 break;
                              }
                           }

                           if (HudManager.pendingSelection == null) {
                              Widgets.count();
                              Widgets.message = "Enable this HUD to edit it.";
                              return;
                           }
                        }

                        HudManager.INSTANCE.openEditor();
                     } catch (LinkageError | RuntimeException var7) {
                        Widgets.diagnostic(var7);

                        try {
                           HudManager.INSTANCE.closeEditor();
                        } catch (LinkageError | RuntimeException var6) {
                        }
                     }
                  }
               }
            }
         } else {
            Widgets.message = "Join a world to edit your HUD.";
         }
      }
   }
}
