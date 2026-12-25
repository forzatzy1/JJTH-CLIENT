package dev.forzatzy.aurora.mixin;
import net.minecraft.*;
import dev.forzatzy.aurora.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=class_355.class,remap=false)
abstract class TabBadge {
 @Inject(method="method_1918",at=@At("RETURN"),cancellable=true)
 private void jjth$badge(class_640 e,CallbackInfoReturnable<class_2561> cir){
  if(cir.getReturnValue()!=null && Link.marked(e.method_2966().id()))cir.setReturnValue(Badges.prefix(cir.getReturnValue()));
 }
}
