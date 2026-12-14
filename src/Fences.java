package railtrip;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import static net.minecraft.world.level.biome.Biomes.*;

final class Fences {
 static Block choose(ServerLevel world,BlockPos center){
  switch(Options.get(7)){
   case 1:return Blocks.SPRUCE_FENCE;
   case 2:return Blocks.OAK_FENCE;
   case 3:return Blocks.CHERRY_FENCE;
  }
  var b=world.getBiome(center);
  if(b.is(BIRCH_FOREST)||b.is(OLD_GROWTH_BIRCH_FOREST))return Blocks.BIRCH_FENCE;
  if(b.is(DAPPLED_FOREST))return Blocks.POPLAR_FENCE;
  if(b.is(DARK_FOREST))return Blocks.DARK_OAK_FENCE;
  if(b.is(PALE_GARDEN))return Blocks.PALE_OAK_FENCE;
  if(b.is(CHERRY_GROVE))return Blocks.CHERRY_FENCE;
  if(b.is(MANGROVE_SWAMP))return Blocks.MANGROVE_FENCE;
  if(b.is(BAMBOO_JUNGLE))return Blocks.BAMBOO_FENCE;
  if(b.is(JUNGLE)||b.is(SPARSE_JUNGLE))return Blocks.JUNGLE_FENCE;
  if(b.is(SAVANNA)||b.is(SAVANNA_PLATEAU)||b.is(WINDSWEPT_SAVANNA)||b.is(DESERT)||b.is(BADLANDS)||b.is(ERODED_BADLANDS))return Blocks.ACACIA_FENCE;
  if(b.is(TAIGA)||b.is(SNOWY_TAIGA)||b.is(OLD_GROWTH_PINE_TAIGA)||b.is(OLD_GROWTH_SPRUCE_TAIGA)||b.is(GROVE)||b.is(SNOWY_SLOPES)||b.is(SNOWY_PLAINS)||b.is(WINDSWEPT_FOREST)||b.is(FROZEN_RIVER)||b.is(SNOWY_BEACH)||b.is(FROZEN_PEAKS)||b.is(JAGGED_PEAKS)||b.is(ICE_SPIKES))return Blocks.SPRUCE_FENCE;
  if(b.is(CRIMSON_FOREST))return Blocks.CRIMSON_FENCE;
  if(b.is(WARPED_FOREST))return Blocks.WARPED_FENCE;
  return Blocks.OAK_FENCE;
 }
}
