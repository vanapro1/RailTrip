import pathlib,subprocess,sys,re,concurrent.futures as cf,zipfile,json,os
P=pathlib.Path
cp=P('cp.txt').read_text().strip()
def make(ver):
 v=tuple(map(int,ver.split('.')))
 old=v[0]==1
 tag='v'+ver.replace('.','_')
 root=P(ver); game='named.jar' if old else 'client.jar'
 if not (root/game).exists():return
 dest=root/'src';dest.mkdir(exist_ok=True)
 def conv(s):
  s=s.replace('1.6.1','1.7.0').replace('railtrip.mixin','railtrip.inject.'+tag).replace('package railtrip;','package railtrip.'+tag+';').replace('railtrip.Route','railtrip.'+tag+'.Route').replace('import railtrip.Driver','import railtrip.'+tag+'.Driver').replace('railtrip.Panel','railtrip.'+tag+'.Panel')
  s=s.replace('path.getLast()','path.get(path.size()-1)').replace('path.getFirst()','path.get(0)').replace('path.removeFirst()','path.remove(0)')
  s=s.replace('CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(d)','(switch(d){case NORTH->FenceBlock.NORTH;case EAST->FenceBlock.EAST;case WEST->FenceBlock.WEST;default->FenceBlock.SOUTH;})')
  if v>=(26,4):s=s.replace('GuiGraphicsExtractor g,int x,int y,float t','GuiGraphicsExtractor g').replace('super.extractRenderState(g,x,y,t)','super.extractRenderState(g)')
  if v<(26,2):
   s=s.replace('mc.gui.screen()','mc.screen').replace('.gui.setScreen(','.setScreen(')
  if v<(26,3):
   s=s.replace('s.is(BlockTags.ORES)','s.is(Blocks.COAL_ORE)||s.is(Blocks.IRON_ORE)||s.is(Blocks.COPPER_ORE)||s.is(Blocks.GOLD_ORE)||s.is(Blocks.DIAMOND_ORE)||s.is(Blocks.REDSTONE_ORE)||s.is(Blocks.LAPIS_ORE)||s.is(Blocks.EMERALD_ORE)')
   s=s.replace('  if(b.is(DAPPLED_FOREST))return Blocks.POPLAR_FENCE;','')
   s=s.replace('soil.is(BlockTags.GRASS_BLOCKS)||','')
  if old:
   s=s.replace('method="tick"','method="method_5773"').replace('method="init"','method="method_25426"').replace('method="keyPress"','method="method_1466"')
   s=s.replace('rider.sendOverlayMessage(','rider.displayClientMessage(').replace('toShortString()));','toShortString()),true);')

   s=s.replace('BlockTags.OVERWORLD_NATURAL_LOGS','BlockTags.LOGS')
   if v<(1,21,11):s=s.replace('vehicle.minecart.','vehicle.')
   s=s.replace('var b=c.getCurrentBlockPosOrRailBelow();','var b=c.blockPosition(); if(rail(w.getBlockState(b.below())))b=b.below();')
   s=s.replace('net.minecraft.client.gui.GuiGraphicsExtractor','net.minecraft.client.gui.GuiGraphics').replace('GuiGraphicsExtractor g','GuiGraphics g').replace('extractRenderState','render').replace('g.centeredText','g.drawCenteredString')
   if v>=(1,21,6):s=s.replace('void render(','void render(')
   if v<(1,21,9):
    s=s.replace('import net.minecraft.client.input.KeyEvent;','').replace('long window,int action,KeyEvent key,','long window,int key,int scan,int action,int mods,').replace('key.key()','key')
   if v<(1,21,5):
    for name in ['BUSH','FIREFLY_BUSH','WILDFLOWERS','LEAF_LITTER','SHORT_DRY_GRASS','TALL_DRY_GRASS']:
     s=s.replace('Blocks.'+name+',','').replace('&&!state.is(Blocks.'+name+')','')
   if v<(1,21,4):
    s=s.replace('  if(b.is(PALE_GARDEN))return Blocks.PALE_OAK_FENCE;','').replace('||soil.is(Blocks.PALE_MOSS_BLOCK)','')
   if v<(1,20,3):s=s.replace('Blocks.SHORT_GRASS','Blocks.GRASS')
   if v<(1,20):
    s=s.replace('c.level()','c.level').replace('Blocks.PINK_PETALS,','').replace('  if(b.is(CHERRY_GROVE))return Blocks.CHERRY_FENCE;','').replace('Blocks.CHERRY_FENCE','Blocks.BIRCH_FENCE').replace('Blocks.BAMBOO_FENCE','Blocks.JUNGLE_FENCE').replace('Вишня','Берёза')
    s=s.replace('import net.minecraft.client.gui.GuiGraphics;','import com.mojang.blaze3d.vertex.PoseStack;').replace('GuiGraphics g','PoseStack g').replace('g.drawCenteredString(font','drawCenteredString(g,font')
   if v<(1,19,3):
    s=s.replace('),\n    b->','),b->')
    s=re.sub(r'Button.builder\((.*?),b->(.*?)\).bounds\((.*?)\).build\(\)',r'new Button(\3,\1,b->\2)',s)
   if v<(1,19):
    s=s.replace('Blocks.MUD,','').replace('Blocks.SCULK,','').replace('||soil.is(Blocks.MUD)','').replace('||soil.is(Blocks.MANGROVE_ROOTS)','').replace('  if(b.is(MANGROVE_SWAMP))return Blocks.MANGROVE_FENCE;','')
    s=s.replace('Component.literal(','new net.minecraft.network.chat.TextComponent(').replace('Blocks.OCHRE_FROGLIGHT','Blocks.GLOWSTONE').replace('Blocks.PEARLESCENT_FROGLIGHT','Blocks.SHROOMLIGHT').replace('Охра','Светокамень').replace('Жемчуг','Грибосвет')
   if v<(1,18):
    s=s.replace('s.is(BlockTags.TERRACOTTA)','s.is(Blocks.TERRACOTTA)').replace('var b=world.getBiome(center);','var b=world.registryAccess().registryOrThrow(net.minecraft.core.Registry.BIOME_REGISTRY).getResourceKey(world.getBiome(center));').replace('b.is(','b.get().equals(')
    s=s.replace('OLD_GROWTH_BIRCH_FOREST','TALL_BIRCH_FOREST').replace('OLD_GROWTH_PINE_TAIGA','GIANT_TREE_TAIGA').replace('OLD_GROWTH_SPRUCE_TAIGA','GIANT_SPRUCE_TAIGA').replace('SNOWY_PLAINS','SNOWY_TUNDRA').replace('WINDSWEPT_SAVANNA','SHATTERED_SAVANNA').replace('WINDSWEPT_FOREST','WOODED_MOUNTAINS').replace('SPARSE_JUNGLE','JUNGLE_EDGE')
    for n in ['GROVE','SNOWY_SLOPES','FROZEN_PEAKS','JAGGED_PEAKS']:s=s.replace('||b.get().equals('+n+')','')
  if v>=(1,18) and v<(1,18,2):s=s.replace('var b=world.getBiome(center);','var b=world.registryAccess().registryOrThrow(net.minecraft.core.Registry.BIOME_REGISTRY).getResourceKey(world.getBiome(center));').replace('b.is(','b.get().equals(')
  if v<(1,17):
   for name in ['AZALEA','CALCITE','DEEPSLATE','DRIPSTONE_BLOCK','FLOWERING_AZALEA','GLOW_LICHEN','HANGING_ROOTS','INFESTED_DEEPSLATE','MOSS_BLOCK','POINTED_DRIPSTONE','POWDER_SNOW','ROOTED_DIRT','TUFF']:
    s=s.replace('Blocks.'+name+',','')
   s=s.replace('||soil.is(Blocks.MOSS_BLOCK)','').replace('||s.is(Blocks.COPPER_ORE)','').replace('BlockTags.DIRT','Blocks.DIRT').replace('ParticleTypes.ELECTRIC_SPARK','ParticleTypes.CRIT')
   s=s.replace('.hasBlockEntity()','.getBlock().isEntityBlock()').replace('mob.getBlockX()','(int)Math.floor(mob.getX())').replace('mob.getBlockZ()','(int)Math.floor(mob.getZ())').replace('v.horizontalDistanceSqr()','(v.x*v.x+v.z*v.z)').replace('c.getFirstPassenger()','!c.getPassengers().isEmpty()&&c.getPassengers().get(0)').replace('addRenderableWidget','addButton')
  if (1,16)<=v<(1,16,2):
   s=s.replace('var b=world.registryAccess().registryOrThrow(net.minecraft.core.Registry.BIOME_REGISTRY).getResourceKey(world.getBiome(center));','var b=world.getBiome(center);').replace('b.get().equals(','b.equals(').replace('||s.is(BlockTags.BASE_STONE_NETHER)','').replace('||s.is(BlockTags.BASE_STONE_OVERWORLD)','')
  if v<(1,16):
   s=s.replace('method_25426','init()V')
   s=s.replace('import com.mojang.blaze3d.vertex.PoseStack;','').replace('PoseStack g,int x','int x').replace('super.render(g,x','super.render(x').replace('drawCenteredString(g,font,','drawCenteredString(font,').replace('drawCenteredString(font,title,','drawCenteredString(font,title.getString(),')
   s=s.replace('private Component text','private String text').replace('return new net.minecraft.network.chat.TextComponent(labels','return (labels')
   s=re.sub(r'new net.minecraft.network.chat.TextComponent\(("(?:Сбросить|Готово|RailTrip  ·  1.7.0)")\)',r'\1',s)
   s=s.replace('var b=world.registryAccess().registryOrThrow(net.minecraft.core.Registry.BIOME_REGISTRY).getResourceKey(world.getBiome(center));','var b=world.getBiome(center);').replace('b.get().equals(','b.equals(')
   s='\n'.join(l for l in s.splitlines() if 'CRIMSON_FOREST' not in l and 'WARPED_FOREST' not in l)
   s=s.replace('Blocks.SHROOMLIGHT','Blocks.SEA_LANTERN').replace('Грибосвет','Морской').replace('||s.is(BlockTags.BASE_STONE_NETHER)','').replace('||s.is(BlockTags.BASE_STONE_OVERWORLD)','').replace('c.blockPosition()','c.getCommandSenderBlockPosition()').replace('p.isHolding(Items.COMPASS)','(p.getMainHandItem().getItem()==Items.COMPASS||p.getOffhandItem().getItem()==Items.COMPASS)').replace('Vec3.atBottomCenterOf(dest)','new Vec3(dest.getX()+.5,dest.getY(),dest.getZ()+.5)')
   s=s.replace('.is(Blocks.','.getBlock().equals(Blocks.').replace('.is(kind.getBlock())','.getBlock().equals(kind.getBlock())').replace('.is(material)','.getBlock().equals(material)')

  if v<(1,15):
   s=s.replace('||s.is(BlockTags.FLOWERS)','||s.getBlock() instanceof FlowerBlock').replace('&&!state.is(BlockTags.FLOWERS)','&&!(state.getBlock() instanceof FlowerBlock)').replace('.toShortString()', '.toString()')
   for k in ['c','mob']:
    for a in 'XYZ':s=s.replace(k+'.get'+a+'()',k+'.'+a.lower())
  return s.replace('net.minecraft.network.chat.new ','new ')
 for src in P('../src').glob('*.java'):(dest/src.name).write_text(conv(src.read_text(encoding='utf8')),encoding='utf8')
 release=16 if v<(1,18) else 17 if v<(1,20,5) else 21 if old else 25
 def run(cmd,log):
  with open(root/log,'w',encoding='utf8') as f:return subprocess.call(cmd,cwd=root,stdout=f,stderr=f)
 if run(['javac','-J-Duser.language=en','-proc:none','-encoding','UTF-8','--release',str(release),'-cp',game+';'+cp,'-d','classes']+['src/'+p.name for p in dest.glob('*.java')],'compile.log'):
  print(ver,'error',flush=True);return
 print(ver,'build',flush=True)
 if old and 'remap' in sys.argv:
  if run(['java','-jar','../../tr.jar','classes','mod.jar','all.tiny','named','intermediary','named.jar','--ignoreConflicts'],'remap.log'):print(ver,'REMAP FAILED',flush=True)
if __name__=='__main__':
 vs=[v for v in sys.argv[1:] if v[0].isdigit()] or [p.name for p in P().glob('[12]*') if p.is_dir()]
 with cf.ThreadPoolExecutor(2) as ex:list(ex.map(make,vs))
