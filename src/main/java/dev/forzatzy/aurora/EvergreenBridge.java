package dev.forzatzy.aurora;

import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.List;
import org.polyfrost.oneconfig.api.hud.v1.HudManager;
import org.polyfrost.oneconfig.api.toggle.v1.ModToggle;
import org.polyfrost.oneconfig.internal.ui.api.ConfigData;
import org.polyfrost.oneconfig.internal.ui.hud.HudModCardData;
import org.polyfrost.oneconfig.internal.ui.hud.HudModCardDataKt;

final class EvergreenBridge implements Widgets.Slot {
   private final org.polyfrost.oneconfig.api.hud.v1.Hud provider;
   private final ModToggle toggle;

   private EvergreenBridge(org.polyfrost.oneconfig.api.hud.v1.Hud var1, ModToggle var2) {
      this.provider = var1;
      this.toggle = var2;
   }

   private static void bind(org.polyfrost.oneconfig.api.hud.v1.Hud var0, ModToggle var1) {
      if (var0.getClass().getName().startsWith("org.polyfrost.evergreenhud.client.hud.")) {
         Integer var2 = Widgets.byName.get(var0.getClass().getSimpleName());
         if (var2 != null) {
            Widgets.slots[var2] = new EvergreenBridge(var0, var1);
         }
      }
   }

   static long visible() {
      long var0 = 0L;

      for (org.polyfrost.oneconfig.api.hud.v1.Hud var3 : HudManager.instances()) {
         Integer var4 = Widgets.byName.get(var3.getClass().getSimpleName());
         if (var4 != null && var3.getClass().getName().startsWith("org.polyfrost.evergreenhud.client.hud.") && var3.getHudEnabled()) {
            var0 |= 1L << var4;
         }
      }

      return var0;
   }

   static void connect() {
      for (org.polyfrost.oneconfig.api.hud.v1.Hud var1 : HudManager.INSTANCE.providers()) {
         bind(var1, null);
      }

      try {
         for (ConfigData var5 : HudModCardDataKt.hudModCardConfigs()) {
            if (var5 instanceof HudModCardData var2) {
               bind(var2.getHud(), var2.getToggle());
            }
         }
      } catch (LinkageError | RuntimeException var3) {
         System.getLogger("JJTH").log(Level.DEBUG, "Using registered HUD providers", var3);
      }
   }

   List<? extends org.polyfrost.oneconfig.api.hud.v1.Hud> placed() {
      return HudManager.INSTANCE.getHudsOfType(this.provider.getClass());
   }

   @Override
   public boolean enabled() {
      if (this.toggle != null) {
         return this.toggle.isEnabled();
      } else {
         for (org.polyfrost.oneconfig.api.hud.v1.Hud var2 : this.placed()) {
            if (var2.getHudEnabled()) {
               return true;
            }
         }

         return false;
      }
   }

   @Override
   public int instances() {
      return this.placed().size();
   }

   private static float safe(float var0, float var1) {
      return Float.isFinite(var0) && var0 > 0.0F ? var0 : var1;
   }

   private static float width() {
      return safe(HudManager.guiScreenWidth, safe(HudManager.getLayoutReferenceWidth(), 960.0F));
   }

   private static float height() {
      return safe(HudManager.guiScreenHeight, safe(HudManager.getLayoutReferenceHeight(), 540.0F));
   }

   private static float scaled(org.polyfrost.oneconfig.api.hud.v1.Hud var0, boolean var1) {
      return safe(var1 ? var0.getScaledWidth() : var0.getScaledHeight(), var1 ? 120.0F : 40.0F);
   }

   private static void place(org.polyfrost.oneconfig.api.hud.v1.Hud var0, float var1, float var2) {
      var0.setAbsolutePosition(
         Math.clamp(var1, 0.0F, Math.max(0.0F, width() - scaled(var0, true))), Math.clamp(var2, 0.0F, Math.max(0.0F, height() - scaled(var0, false)))
      );
   }

   private void newHud() {
      org.polyfrost.oneconfig.api.hud.v1.Hud var1 = this.provider.make(null);
      float var2 = width();
      float var3 = height();
      float var4 = scaled(var1, true);
      float var5 = scaled(var1, false);
      ArrayList<java.awt.geom.Rectangle2D.Float> var6 = new ArrayList();

      for (Widgets.Slot var10 : Widgets.slots) {
         if (var10 instanceof EvergreenBridge var11) {
            for (org.polyfrost.oneconfig.api.hud.v1.Hud var13 : var11.placed()) {
               if (var13.getHudEnabled()) {
                  var6.add(
                     new java.awt.geom.Rectangle2D.Float(var13.getX() - 5.0F, var13.getY() - 5.0F, scaled(var13, true) + 10.0F, scaled(var13, false) + 10.0F)
                  );
               }
            }
         }
      }

      float var15 = 8.0F;
      float var16 = 8.0F;

      label56:
      for (int var17 = 0; var17 < 6; var17++) {
         float var18 = var17 % 2 == 0 ? 8.0F + var17 / 2 * (var4 + 8.0F) : var2 - 8.0F - var4 - var17 / 2 * (var4 + 8.0F);
         if (!(var18 < 0.0F) && !(var18 + var4 > var2)) {
            for (float var19 = 8.0F; var19 + var5 < var3 - 8.0F; var19 += 8.0F) {
               boolean var20 = true;

               for (java.awt.geom.Rectangle2D.Float var14 : var6) {
                  if (var14.intersects(var18, var19, var4, var5)) {
                     var20 = false;
                     break;
                  }
               }

               if (var20) {
                  var15 = var18;
                  var16 = var19;
                  break label56;
               }
            }
         }
      }

      place(var1, var15, var16);
      HudManager.addInstance(var1);
      var1.setHudEnabled(true);
      var1.save();
      HudManager.invalidate();
   }

   @Override
   public void set(boolean var1) {
      var var2 = this.placed();
      if (var2.isEmpty()) {
         if (var1) {
            this.newHud();
         }
      } else if (this.toggle != null) {
         this.toggle.setEnabled(var1);
      } else {
         for (org.polyfrost.oneconfig.api.hud.v1.Hud var4 : var2) {
            var4.setHudEnabled(var1);
            var4.save();
         }

         HudManager.invalidate();
      }
   }
}
