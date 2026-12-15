package railtrip;
import java.util.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.*;
public final class Selector implements IMixinConfigPlugin {
 public void onLoad(String p){}
 public String getRefMapperConfig(){return null;}
 public boolean shouldApplyMixin(String t,String m){return true;}
 public void acceptTargets(Set<String> own,Set<String> other){}
 public List<String> getMixins(){
  var loader=FabricLoader.getInstance();
  String mc=loader.getModContainer("minecraft").orElseThrow().getMetadata().getVersion().getFriendlyString();
  String prefix="v"+mc.replace('.','_')+".";
  System.out.println("[RailTrip] Minecraft "+mc+" adapter "+prefix);
  return loader.getEnvironmentType()==EnvType.CLIENT?List.of(prefix+"CartMixin",prefix+"PauseMenu",prefix+"Keys"):List.of(prefix+"CartMixin");
 }
 public void preApply(String t,ClassNode n,String m,IMixinInfo i){}
 public void postApply(String t,ClassNode n,String m,IMixinInfo i){}
}
