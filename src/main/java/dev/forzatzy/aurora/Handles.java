package dev.forzatzy.aurora;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_332;
import org.polyfrost.oneconfig.api.hud.v1.HudManager;

final class Handles {
   static final List<Handles.Handle> list = new ArrayList<>();
   static Handles.Handle held;
   static float fx;
   static float fy;
   static double dx;
   static double dy;

   static void paint(class_332 var0, int var1, int var2, int var3, int var4) {
      list.clear();
      float var5 = HudManager.guiScreenWidth;
      float var6 = HudManager.guiScreenHeight;
      if (var5 > 0.0F && var6 > 0.0F) {
         fx = var5 / var1;
         fy = var6 / var2;

         for (org.polyfrost.oneconfig.api.hud.v1.Hud var8 : HudManager.instances()) {
            if (var8.getHudEnabled() && var8.getClass().getName().startsWith("org.polyfrost.evergreenhud.")) {
               Handles.Handle var9 = new Handles.Handle(var8, var8.getX() / fx, var8.getY() / fy, var8.getScaledWidth() / fx, var8.getScaledHeight() / fy);
               if (var9.w > 0.0F && var9.h > 0.0F && var9.w < var1 && var9.h < var2) {
                  list.add(var9);
                  LiveLayout.outline(
                     var0,
                     Math.round(var9.x) - 1,
                     Math.round(var9.y) - 1,
                     Math.round(var9.w) + 2,
                     Math.round(var9.h) + 2,
                     (held != null ? held.widget != var8 : !var9.hit(var3, var4)) ? 2056433865 : -8592388
                  );
               }
            }
         }
      }
   }

   static boolean pick(double var0, double var2) {
      for (int var4 = list.size() - 1; var4 >= 0; var4--) {
         Handles.Handle var5 = list.get(var4);
         if (var5.hit(var0, var2)) {
            held = var5;
            dx = var0 - var5.x;
            dy = var2 - var5.y;
            return true;
         }
      }

      return false;
   }

   static void drag(double var0, double var2) {
      if (held != null) {
         org.polyfrost.oneconfig.api.hud.v1.Hud var4 = held.widget;
         var4.setAbsolutePosition(
            Math.clamp((float)(var0 - dx) * fx, 0.0F, Math.max(0.0F, HudManager.guiScreenWidth - var4.getScaledWidth())),
            Math.clamp((float)(var2 - dy) * fy, 0.0F, Math.max(0.0F, HudManager.guiScreenHeight - var4.getScaledHeight()))
         );
      }
   }

   static void release() {
      Handles.Handle var0 = held;
      held = null;
      if (var0 != null) {
         var0.widget.save();
         HudManager.invalidate();
      }
   }

   record Handle(org.polyfrost.oneconfig.api.hud.v1.Hud widget, float x, float y, float w, float h) {
      boolean hit(double var1, double var3) {
         return var1 >= this.x - 1.0F && var1 < this.x + this.w + 1.0F && var3 >= this.y - 1.0F && var3 < this.y + this.h + 1.0F;
      }
   }
}
