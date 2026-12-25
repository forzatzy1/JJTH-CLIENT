package dev.forzatzy.aurora;

import net.minecraft.class_11908;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class Inputs {
   public static void open(long var0, int var2, class_11908 var3, CallbackInfo var4) {
      if (!EditorExit.handle(var2, var3, var4)) {
         if (var2 == 1) {
            class_310 var5 = class_310.method_1551();
            if (!(var5.field_1755 instanceof class_442 var6)) {
               if (var5.field_1724 != null && var5.field_1687 != null && var5.field_1755 == null && var5.method_18506() == null) {
                  Purse.tick();
                  int var8 = var3.comp_4795();
                  if (var8 == Prefs.key || var8 == Prefs.quick) {
                     if ((var3.comp_4797() & 14) == 0 || var8 >= 340) {
                        Extras.reset();
                        var5.method_1507((class_437)(var8 == Prefs.quick ? new QuickWheel() : new Wardrobe()));
                        var4.cancel();
                     }
                  }
               }
            } else {
               if (var5.method_18506() == null && ((var3.comp_4797() & 14) == 0 || var3.comp_4795() >= 340) && TitleGarden.key(var6, var3.comp_4795())) {
                  var4.cancel();
               }
            }
         }
      }
   }
}
