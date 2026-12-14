package railtrip.mixin;
import net.minecraft.client.*;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(KeyboardHandler.class)
public abstract class Keys {
 @Inject(method="keyPress",at=@At("HEAD"),cancellable=true)
 private void railtrip$key(long window,int action,KeyEvent key,CallbackInfo ci){
  if(action!=1||key.key()!=82)return;
  var mc=Minecraft.getInstance();
  if(mc.player==null||mc.getSingleplayerServer()==null)return;
  if(mc.gui.screen()==null){mc.gui.setScreen(new railtrip.Panel());ci.cancel();}
  else if(mc.gui.screen() instanceof railtrip.Panel panel){panel.onClose();ci.cancel();}
 }
}
