package railtrip;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.*;
import java.util.Set;
import static railtrip.Route.Cell.*;

public final class Driver {
 private Direction dir,side;
 private BlockPos last;
 private final java.util.ArrayList<BlockPos> path=new java.util.ArrayList<>();
 private int cooldown;
 private static final Set<Block> CUTTABLE=Set.of(Blocks.BUSH,Blocks.FIREFLY_BUSH,Blocks.SWEET_BERRY_BUSH,Blocks.AZALEA,Blocks.FLOWERING_AZALEA,Blocks.WILDFLOWERS,Blocks.PINK_PETALS,Blocks.LEAF_LITTER,Blocks.STONE,Blocks.DEEPSLATE,Blocks.DIRT,Blocks.GRASS_BLOCK,
  Blocks.GRANITE,Blocks.ANDESITE,Blocks.DIORITE,Blocks.TUFF,Blocks.NETHERRACK,Blocks.COARSE_DIRT,
  Blocks.SANDSTONE,Blocks.RED_SANDSTONE,Blocks.CALCITE,Blocks.SHORT_GRASS,Blocks.TALL_GRASS,
  Blocks.FERN,Blocks.LARGE_FERN,Blocks.VINE,Blocks.SNOW,Blocks.MOSS_BLOCK,Blocks.MUD,
  Blocks.SAND,Blocks.GRAVEL,Blocks.RED_SAND,Blocks.CLAY,Blocks.ROOTED_DIRT,Blocks.PODZOL,Blocks.SNOW_BLOCK,Blocks.DRIPSTONE_BLOCK,Blocks.POINTED_DRIPSTONE,Blocks.POWDER_SNOW,Blocks.INFESTED_STONE,Blocks.INFESTED_DEEPSLATE,Blocks.SCULK,Blocks.GLOW_LICHEN,Blocks.HANGING_ROOTS,Blocks.SHORT_DRY_GRASS,Blocks.TALL_DRY_GRASS,Blocks.DEAD_BUSH,Blocks.BROWN_MUSHROOM,Blocks.RED_MUSHROOM);
 private static boolean rail(BlockState s){return s.is(Blocks.RAIL)||s.is(Blocks.POWERED_RAIL);}
 private static boolean light(BlockState s){return s.is(Blocks.SEA_LANTERN)||s.is(Blocks.OCHRE_FROGLIGHT)||s.is(Blocks.PEARLESCENT_FROGLIGHT);}
 private static boolean cut(BlockState s){
  return CUTTABLE.contains(s.getBlock())||s.is(BlockTags.ORES)||s.is(BlockTags.DIRT)||s.is(BlockTags.BASE_STONE_OVERWORLD)||s.is(BlockTags.BASE_STONE_NETHER)||s.is(BlockTags.TERRACOTTA)||s.is(BlockTags.ICE)||s.is(BlockTags.LOGS)||s.is(BlockTags.LEAVES)||s.is(BlockTags.FLOWERS);
 }
 private Route.Cell classify(ServerLevel w,BlockPos at,Player p,boolean floor,boolean fence){
  var s=w.getBlockState(at);
  if(!w.mayInteract(p,at)||s.hasBlockEntity()||s.getDestroySpeed(w,at)<0)return PROTECTED;
  if(s.isAir())return OPEN;
  if(floor&&(s.is(Blocks.WATER)||s.is(Blocks.SEAGRASS)||s.is(Blocks.TALL_SEAGRASS)||s.is(Blocks.KELP)||s.is(Blocks.KELP_PLANT)))return WATER;
  if(!s.getFluidState().isEmpty())return PROTECTED;
  if(rail(s))return RAIL;
  if(fence&&s.is(BlockTags.WOODEN_FENCES))return OPEN;
  if(floor&&Block.canSupportRigidBlock(w,at))return SOLID;
  return cut(s)?CUT:PROTECTED;
 }
 private boolean column(ServerLevel w,BlockPos b,Player rider,boolean middle){
  if(!w.hasChunkAt(b)||!w.isInWorldBounds(b.below())||!w.isInWorldBounds(b.above(3))||!w.getWorldBorder().isWithinBounds(b))return false;
  var f=classify(w,b.below(),rider,true,false);
  if(middle&&!Options.on(4)&&f!=SOLID)return false;
  if(!Options.on(5))for(int h=0;h<3;h++){
   var s=w.getBlockState(b.above(h));
   if(!rail(s)&&!s.is(BlockTags.LEAVES)&&!s.is(BlockTags.LOGS)&&Block.canSupportRigidBlock(w,b.above(h)))return false;
  }
  if(!Route.allowed(f,classify(w,b,rider,false,!middle),classify(w,b.above(),rider,false,false),classify(w,b.above(2),rider,false,false),middle))return false;
  var base=w.getBlockState(b.below());
  if(f==SOLID&&!cut(base)&&!base.is(Blocks.STONE_BRICKS)&&!(middle?base.is(Blocks.REDSTONE_BLOCK):light(base)))return false;
  var cap=w.getBlockState(b.above(3));
  if(!cap.getFluidState().isEmpty())return false;
  return !(cap.getBlock() instanceof FallingBlock)||cut(cap)&&w.mayInteract(rider,b.above(3));
 }
 private boolean clearColumn(ServerLevel w,BlockPos b,boolean middle,Player rider){
  if(Options.on(2))for(int i=-1;i<=2;i++)if(w.getBlockState(b.above(i)).is(BlockTags.LOGS))Trees.fell(w,b.above(i),rider);
  var roof=b.above(3);
  if(w.getBlockState(roof).getBlock() instanceof FallingBlock&&!place(w,roof,Blocks.STONE_BRICKS.defaultBlockState()))return false;
  for(int h=2;h>=0;h--){
   var at=b.above(h);
   var state=w.getBlockState(at);
   if(state.isAir()||h==0&&(middle?rail(state):state.getBlock() instanceof FenceBlock))continue;
   if(!cut(state)||state.hasBlockEntity()||!w.setBlock(at,Blocks.AIR.defaultBlockState(),3))return false;
  }
  return true;
 }
 private boolean drySide(ServerLevel w,BlockPos b){
  if(!w.hasChunkAt(b))return false;
  for(int h=0;h<3;h++)if(!w.getBlockState(b.above(h)).getFluidState().isEmpty())return false;
  return true;
 }
 private void foundation(ServerLevel w,BlockPos deck,Player rider){
  int gap=0;
  for(int depth=1;depth<=13;depth++){
   var at=deck.below(depth);
   if(!w.isInWorldBounds(at)||!w.mayInteract(rider,at))return;
   var state=w.getBlockState(at);
   if(state.hasBlockEntity()||!state.getFluidState().isEmpty())return;
   if(!state.isAir()&&!state.is(Blocks.SHORT_GRASS)&&!state.is(Blocks.TALL_GRASS)
      &&!state.is(Blocks.LEAF_LITTER)&&!state.is(Blocks.SNOW)&&!state.is(Blocks.FERN)
      &&!state.is(Blocks.BUSH)&&!state.is(BlockTags.FLOWERS)){
    if(!Block.canSupportRigidBlock(w,at)||state.is(BlockTags.LEAVES)||state.is(BlockTags.LOGS))return;
    for(int j=gap;j>0;j--){
     var fill=deck.below(j);
     if(!w.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new AABB(fill)).isEmpty())return;
     if(!place(w,fill,Blocks.STONE_BRICKS.defaultBlockState()))return;
    }
    return;
   }
   gap++;
  }
 }
 private boolean row(ServerLevel w,BlockPos center,Player rider){
  if(!column(w,center,rider,true)||!drySide(w,center.relative(side))||!drySide(w,center.relative(side,-1)))return false;
  boolean water=false;
  for(int depth=1;depth<=32;depth++){
   var under=w.getBlockState(center.below(depth));
   if(under.isAir())continue;
   water=under.is(Blocks.WATER)||under.is(Blocks.SEAGRASS)||under.is(Blocks.KELP);
   break;
  }
  if(!clearColumn(w,center,true,rider)||!place(w,center.below(),Blocks.REDSTONE_BLOCK.defaultBlockState()))return false;
  foundation(w,center.below(),rider);
  Block material=Fences.choose(w,center);
  for(int n:new int[]{-1,1}){
   var b=center.relative(side,n);
   if(Options.get(6)==4&&!Options.on(7))continue;
   if(!drySide(w,b.relative(side,n))||!column(w,b,rider,false)||!clearColumn(w,b,false,rider))continue;
   var base=w.getBlockState(b.below());
   var lamp=switch(Options.get(6)){case 1->Blocks.SEA_LANTERN;case 2->Blocks.OCHRE_FROGLIGHT;case 3->Blocks.PEARLESCENT_FROGLIGHT;case 4->Blocks.STONE_BRICKS;default->water||base.is(Blocks.SEA_LANTERN)||base.is(Blocks.WATER)?Blocks.SEA_LANTERN:Blocks.OCHRE_FROGLIGHT;};
   if(!place(w,b.below(),lamp.defaultBlockState()))continue;
   foundation(w,b.below(),rider);
   if(!Options.on(7))continue;
   if(Options.on(2)){
    var outside=b.relative(side,n);
    for(int h=-1;h<=1;h++){
     var trunk=outside.above(h);
     if(w.getBlockState(trunk).is(BlockTags.OVERWORLD_NATURAL_LOGS))Trees.fell(w,trunk,rider);
    }
   }
   var fence=material.defaultBlockState();
   for(var d:new Direction[]{dir,dir.getOpposite()})
    fence=fence.setValue(CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(d),w.getBlockState(b.relative(d)).getBlock() instanceof FenceBlock);
   if(!w.getBlockState(b).is(material))place(w,b,fence);
  }
  return power(w,center,0);
 }
 private boolean place(ServerLevel w,BlockPos at,BlockState state){
  return w.getBlockState(at)==state||w.setBlock(at,state,3);
 }
 private boolean power(ServerLevel w,BlockPos b,int incline){
  var axis=dir.getStepX()==0?RailShape.NORTH_SOUTH:RailShape.EAST_WEST;
  if(incline!=0)axis=RailShape.valueOf("ASCENDING_"+(incline>0?dir:dir.getOpposite()).name());
  var target=Blocks.POWERED_RAIL.defaultBlockState().setValue(PoweredRailBlock.SHAPE,axis).setValue(PoweredRailBlock.POWERED,true);
  if(!w.getBlockState(b).is(Blocks.POWERED_RAIL))w.setBlock(b,target,3);
  if(!w.getBlockState(b).is(Blocks.POWERED_RAIL))return false;
  if(w.getBlockState(b)!=target)w.setBlock(b,target,2);
  return w.getBlockState(b)==target;
 }
 private int surface(ServerLevel w,BlockPos at){
  if(!w.hasChunkAt(at))return 0;
  for(int h=1;h>=-1;h--)if(rail(w.getBlockState(at.above(h))))return h;
  int top=w.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,at.getX(),at.getZ());
  for(int h=Math.min(top-at.getY(),12);h>=-96;h--){
   var floor=at.above(h-1);
   if(!w.isInWorldBounds(floor))break;
   var s=w.getBlockState(floor);
   if(s.is(BlockTags.LOGS)||s.is(BlockTags.LEAVES))continue;
   if(!s.getFluidState().isEmpty()||Block.canSupportRigidBlock(w,floor))return h;
  }
  return 0;
 }
 private boolean extend(ServerLevel w,Player rider){
  var tail=path.getLast();
  int incoming=path.size()>1?tail.getY()-path.get(path.size()-2).getY():
    rail(w.getBlockState(tail.relative(dir.getOpposite()).above()))?-1:0;
  var ahead=tail.relative(dir);
  int[] heights=new int[13];
  for(int i=0;i<heights.length;i++)heights[i]=surface(w,ahead.relative(dir,i));
  int grade=Options.on(1)?Route.plan(incoming,heights):0;
  var dest=ahead.above(grade);
  if(!row(w,dest,rider)){
   if(grade!=0&&row(w,ahead,rider)){grade=0;dest=ahead;}
   else if(Options.on(1)&&grade!=1&&incoming>=0&&row(w,ahead.above(),rider)){grade=1;dest=ahead.above();}
   else return false;
  }
  if(!power(w,tail,Route.incline(incoming,grade))||!power(w,dest,grade<0?-1:0))return false;
  path.add(dest);
  return true;
 }
 private void moveMobs(ServerLevel w,BlockPos b){
  var area=new AABB(b).inflate(.35,2,.35).expandTowards(dir.getStepX()*4,3,dir.getStepZ()*4);
  for(Mob mob:w.getEntitiesOfClass(Mob.class,area)){
   if(mob.isPassenger()||mob.isVehicle()||!mob.isAlive())continue;
   boolean moved=false;
   for(int offset:new int[]{2,-2,3,-3,4,-4}){
    var base=dir.getStepX()==0?new BlockPos(b.getX(),b.getY(),mob.getBlockZ()):new BlockPos(mob.getBlockX(),b.getY(),b.getZ());
    var dest=base.relative(side,offset);
    if(!w.hasChunkAt(dest)||!w.getWorldBorder().isWithinBounds(dest)||!Block.canSupportRigidBlock(w,dest.below()))continue;
    var floor=w.getBlockState(dest.below());
    if(floor.is(Blocks.MAGMA_BLOCK)||floor.is(Blocks.CAMPFIRE)||floor.is(Blocks.CACTUS))continue;
    var v=Vec3.atBottomCenterOf(dest);
    var box=mob.getBoundingBox().move(v.subtract(mob.position()));
    if(!w.noCollision(mob,box)||w.containsAnyLiquid(box)||!w.getBlockState(dest).isAir())continue;
    mob.teleportTo(v.x,v.y,v.z);
    moved=true;break;
   }
   if(!moved)mob.push(dir.getStepX()*.36,.08,dir.getStepZ()*.36);
  }
 }
 public void tick(Minecart c,ServerLevel w,Player rider){
  if(!rider.mayBuild())return;
  var b=c.getCurrentBlockPosOrRailBelow();
  if(dir==null){
   if(!rail(w.getBlockState(b)))return;
   var v=c.getDeltaMovement();
   dir=v.horizontalDistanceSqr()<.001?rider.getDirection():Math.abs(v.x)>Math.abs(v.z)?
    (v.x>0?Direction.EAST:Direction.WEST):(v.z>0?Direction.SOUTH:Direction.NORTH);
   side=dir.getClockWise();
  }
  if(cooldown>0){cooldown--;c.setDeltaMovement(Vec3.ZERO);return;}
  if(!b.equals(last)){
   if(path.size()>1&&path.get(1).equals(b))path.removeFirst();
   if(path.isEmpty()||!path.getFirst().equals(b)){
    path.clear();
    if(!rail(w.getBlockState(b))||!row(w,b,rider)){cooldown=10;c.setDeltaMovement(Vec3.ZERO);return;}
    path.add(b);
   }
   int distance=switch(Options.get(8)){case 0->4;case 2->10;default->6;};
   while(path.size()<distance&&extend(w,rider)){}
   last=b;
  }
  if(!w.getBlockState(b).is(Blocks.POWERED_RAIL)||path.size()>1&&!w.getBlockState(path.get(1)).is(Blocks.POWERED_RAIL)){
   path.clear();last=null;c.setDeltaMovement(Vec3.ZERO);return;
  }
  if(path.size()<3){
   rider.sendOverlayMessage(net.minecraft.network.chat.Component.literal("RailTrip • Проход закрыт впереди "+path.getLast().relative(dir).toShortString()));
   last=null;cooldown=10;c.setDeltaMovement(Vec3.ZERO);return;
  }
  var next=path.get(1);
  if(!w.getBlockState(next.above()).isAir()||!w.getBlockState(next.above(2)).isAir()){
   if(!row(w,next,rider)){c.setDeltaMovement(Vec3.ZERO);cooldown=10;return;}
   power(w,next,Route.incline(next.getY()-b.getY(),path.get(2).getY()-next.getY()));
  }
  if(Options.on(3)&&(w.getGameTime()&1)==0)moveMobs(w,b);
  double speed=switch(Options.get(0)){case 0->.18;case 2->.4;default->.34;};
  if(Options.on(9))w.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,c.getX(),c.getY()+.2,c.getZ(),2,.3,.05,.3,.03);
  c.setDeltaMovement(dir.getStepX()*speed,0,dir.getStepZ()*speed);
 }
}





