package dev.forzatzy.aurora;

import net.minecraft.class_11908;
import net.minecraft.class_310;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

final class EditorExit {
   static boolean handle(int var0, class_11908 var1, CallbackInfo var2) {
      if (var0 == 1 && var1.comp_4795() == 256) {
         class_310 var3 = class_310.method_1551();
         class_437 var4 = var3.field_1755;
         if (var4 != null && var4.getClass().getName().equals("org.polyfrost.oneconfig.internal.ui.compose.impls.HudEditorUIScreen")) {
            var2.cancel();
            var3.method_1507(null);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
