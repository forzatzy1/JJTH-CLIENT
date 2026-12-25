package dev.forzatzy.aurora;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_10055;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class ShieldOwners {
   private static final ThreadLocal<Integer> active = new ThreadLocal<>();
   private static final Map<Integer, Dragon.Skin> textures = new HashMap<>();

   static Dragon.Skin surface(Dragon var0) {
      return textures.computeIfAbsent(var0.index, var0x -> new Dragon.Skin("shield_item_" + var0x));
   }

   public static void start(int var0) {
      active.set(var0);
   }

   public static void end() {
      active.remove();
   }

   static int current() {
      Integer var0 = active.get();
      return var0 == null ? Loadout.shieldId() : var0;
   }

   public static int wearer(Object var0) {
      if (var0 instanceof class_10055 var1) {
         if (Gallery.preview(var1)) {
            return Loadout.shieldId();
         }

         class_746 var2 = class_310.method_1551().field_1724;
         if (var2 != null) {
            if (var2.method_5628() != var1.field_53528) {
               return Festival.shield(Link.peerSequence(var1));
            }

            return Loadout.shieldId();
         }
      }

      return -1;
   }
}
