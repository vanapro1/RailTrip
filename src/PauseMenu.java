package railtrip.mixin;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PauseScreen.class)
public abstract class PauseMenu extends Screen {
 protected PauseMenu(Component title){super(title);}
 @Inject(method="init",at=@At("TAIL"))
 private void railtrip$settings(CallbackInfo ci){
  if(minecraft.getSingleplayerServer()==null||children().isEmpty())return;
  addRenderableWidget(Button.builder(Component.literal("RailTrip  ·  1.6.1"),
    b->minecraft.gui.setScreen(new railtrip.Panel(this))).bounds(6,6,104,20).build());
 }
}
