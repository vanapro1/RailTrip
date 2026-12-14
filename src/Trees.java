package railtrip;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

final class Trees {
 static boolean natural(BlockState s){
  return s.is(BlockTags.LEAVES)&&s.hasProperty(LeavesBlock.PERSISTENT)&&!s.getValue(LeavesBlock.PERSISTENT)&&s.getFluidState().isEmpty();
 }
 static void fell(ServerLevel w,BlockPos start,Player player){
  var kind=w.getBlockState(start);
  if(!kind.is(BlockTags.OVERWORLD_NATURAL_LOGS))return;
  var logs=new HashSet<BlockPos>();
  var q=new ArrayDeque<BlockPos>();
  logs.add(start);q.add(start);
  boolean rooted=false;
  while(!q.isEmpty()){
   var p=q.remove();
   if(!w.mayInteract(player,p)||!w.getWorldBorder().isWithinBounds(p))return;
   var soil=w.getBlockState(p.below());
   if(soil.is(BlockTags.DIRT)||soil.is(BlockTags.GRASS_BLOCKS)||soil.is(Blocks.GRASS_BLOCK)||soil.is(Blocks.PODZOL)||soil.is(Blocks.MYCELIUM)||soil.is(Blocks.PALE_MOSS_BLOCK)||soil.is(Blocks.SNOW_BLOCK)||soil.is(Blocks.MUD)||soil.is(Blocks.MOSS_BLOCK)||soil.is(Blocks.MANGROVE_ROOTS))rooted=true;
   for(var mut:BlockPos.betweenClosed(p.offset(-1,-1,-1),p.offset(1,1,1))){
    if(logs.contains(mut)||!w.hasChunkAt(mut)||!w.getBlockState(mut).is(kind.getBlock()))continue;
    if(logs.size()>=384||Math.abs(mut.getX()-start.getX())>10||Math.abs(mut.getZ()-start.getZ())>10||Math.abs(mut.getY()-start.getY())>48)return;
    var n=mut.immutable();logs.add(n);q.add(n);
   }
  }
  if(!rooted||logs.size()<2)return;
  var leaves=new HashSet<BlockPos>();
  var ownDistance=new HashMap<BlockPos,Integer>();
  q.addAll(logs);
  var external=new HashSet<BlockPos>();
  for(int depth=0;depth<=6;depth++){
   for(int count=q.size();count>0;count--){
    var p=q.remove();
    for(var d:Direction.values()){
     var n=p.relative(d);
     if(logs.contains(n)||leaves.contains(n)||!w.hasChunkAt(n))continue;
     var s=w.getBlockState(n);
     if(s.is(BlockTags.LOGS))external.add(n);
     if(depth<6&&natural(s)&&leaves.size()<2048&&w.getWorldBorder().isWithinBounds(n)&&w.mayInteract(player,n)){
      leaves.add(n);ownDistance.put(n,depth+1);q.add(n);
     }
    }
   }
  }
  if(leaves.size()<3)return;
  q.clear();q.addAll(external);
  var visited=new HashSet<BlockPos>();
  for(int depth=0;depth<6;depth++){
   for(int count=q.size();count>0;count--){
    var p=q.remove();
    for(var d:Direction.values()){
     var n=p.relative(d);
     if(ownDistance.containsKey(n)&&visited.add(n)){
      if(depth+1<=ownDistance.get(n))leaves.remove(n);
      q.add(n);
     }
    }
   }
  }
  for(var p:leaves)w.setBlock(p,Blocks.AIR.defaultBlockState(),3);
  for(var p:logs)w.setBlock(p,Blocks.AIR.defaultBlockState(),3);
 }
}

