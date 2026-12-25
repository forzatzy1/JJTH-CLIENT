package dev.forzatzy.aurora;

import net.minecraft.class_310;
import net.minecraft.class_5498;
import net.minecraft.class_638;
import net.minecraft.class_746;

final class EmoteCamera {
   private static final class_5498 FRONT = class_5498.field_26666;
   private static class_5498 previous;
   private static class_746 actor;
   private static class_638 world;

   private static void change(class_310 var0, class_5498 var1) {
      if (var0.field_1690.method_31044() != var1) {
         var0.field_1690.method_31043(var1);
         if (var0.field_1769 != null) {
            var0.field_1769.method_3292();
         }
      }
   }

   static void begin() {
      class_310 var0 = class_310.method_1551();
      if (var0.field_1724 != null && var0.field_1687 != null && var0.field_1724.method_5805() && Aurora.locker.get(3) >= 0) {
         class_5498 var1 = var0.field_1690.method_31044();
         if (previous == null || var1 != FRONT) {
            previous = var1;
         }

         actor = var0.field_1724;
         world = var0.field_1687;
         change(var0, FRONT);
         Moves.playSound();
      }
   }

   static void tick() {
      if (actor != null) {
         class_310 var0 = class_310.method_1551();
         if (var0.field_1724 == actor && var0.field_1687 == world && actor.method_5805()) {
            if (var0.field_1690.method_31044() != FRONT) {
               previous = null;
            }

            if (var0.field_1755 instanceof Wardrobe var1 && var1.emote >= 0) {
               finish();
            } else {
               if (!Aurora.active()) {
                  finish();
               }
            }
         } else {
            leave();
         }
      }
   }

   static void finish() {
      Moves.silence();
      if (actor != null) {
         class_310 var0 = class_310.method_1551();
         class_5498 var1 = previous;
         previous = null;
         actor = null;
         world = null;
         if (var1 != null && var0.field_1690.method_31044() == FRONT) {
            change(var0, var1);
         }
      }
   }

   static void leave() {
      finish();
      Aurora.locker.stop();
   }

   static void observe(boolean var0) {
      if (var0 && actor == null) {
         begin();
      }
   }
}
