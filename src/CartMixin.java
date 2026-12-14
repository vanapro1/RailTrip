package railtrip.mixin; import railtrip.Driver;
import net.minecraft.world.entity.vehicle.minecart.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractMinecart.class)
public abstract class CartMixin {
 @Unique private Driver railtrip$driver;
 @Inject(method="tick",at=@At("HEAD"))
 private void railtrip$drive(CallbackInfo ci){
  if((Object)this instanceof Minecart c && c.level() instanceof ServerLevel w){
   if(c.getFirstPassenger() instanceof Player p && p.isHolding(Items.COMPASS)){
    if(railtrip$driver==null)railtrip$driver=new Driver();
    railtrip$driver.tick(c,w,p);
   }else railtrip$driver=null;
  }
 }
}

