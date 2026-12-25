package dev.forzatzy.aurora.mixin;
import net.minecraft.*;
import dev.forzatzy.aurora.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=class_897.class,remap=false)
abstract class WorldBadge {
 @Inject(method="method_62426",at=@At("RETURN"),cancellable=true)
 private void jjth$badge(class_1297 e,CallbackInfoReturnable<class_2561> cir){
  if(cir.getReturnValue()!=null && e instanceof class_1657 && Link.marked(e.method_5667()))cir.setReturnValue(Badges.prefix(cir.getReturnValue()));
 }
}
