package dev.polv.xcraft.integration;

import dev.polv.xcraft.*;
import dev.polv.xcraft.config.*;
import dev.polv.xcraft.local.LocalAccess;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.AABB;

/** Development-only real gameplay regression; no commands, restores configuration and player state. */
public final class RegressionIntegration {
 private static final AtomicBoolean started = new AtomicBoolean();
 public static volatile boolean finished;
 private static int assertions;
 public static void tick(Minecraft client) {
  if(client.player==null || client.getSingleplayerServer()==null || !started.compareAndSet(false,true)) return;
  var server=client.getSingleplayerServer(); var id=client.player.getUUID();
  server.execute(()-> {
   ServerPlayer p=server.getPlayerList().getPlayer(id); if(p==null)return;
   Map<String,Integer> blocks=XcraftConfig.overrides(Overrides.BLOCK), mobs=XcraftConfig.overrides(Overrides.MOB);
   int xp=XcraftConfig.get(Multiplier.XP);
   try {
    check(!p.isCreative(),"survival"); check(LocalAccess.allowed(server,id),"owner"); check(!LocalAccess.allowed(server,UUID.randomUUID()),"other owner rejected");
    check(!net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.Commands.LEVEL_GAMEMASTERS).test(p.createCommandSourceStack()),"cheats disabled");
    var level=p.level();
    XcraftConfig.setOverride(Overrides.BLOCK,"nether_quartz_ore",1);
    check(breakBlock(p,Blocks.NETHER_QUARTZ_ORE,Items.QUARTZ,pick(p,null,0))==1,"baseline quartz");
    XcraftConfig.setOverride(Overrides.BLOCK,"nether_quartz_ore",64);
    check(breakBlock(p,Blocks.NETHER_QUARTZ_ORE,Items.QUARTZ,pick(p,null,0))==64,"quartz x64");
    check(breakBlock(p,Blocks.NETHER_QUARTZ_ORE,Items.NETHER_QUARTZ_ORE,pick(p,Enchantments.SILK_TOUCH,1))==1,"silk ore remains one");
    XcraftConfig.setOverride(Overrides.BLOCK,"nether_quartz_ore",3);
    Set<Integer> fortune=new TreeSet<>();
    for(int n=0;n<24;n++) { int count=breakBlock(p,Blocks.NETHER_QUARTZ_ORE,Items.QUARTZ,pick(p,Enchantments.FORTUNE,3)); check(count>=3 && count<=12 && count%3==0,"fortune multiplied once"); fortune.add(count); }
    check(fortune.size()>1,"fortune varied");
    XcraftConfig.setOverride(Overrides.BLOCK,"lapis_ore",64);
    int lapis=breakBlock(p,Blocks.LAPIS_ORE,Items.LAPIS_LAZULI,pick(p,null,0));
    check(lapis>=256 && lapis<=576 && lapis%64==0,"multi-item legal stacks");
    XcraftConfig.setOverride(Overrides.BLOCK,"stone",3);
    check(breakBlock(p,Blocks.STONE,Items.COBBLESTONE,pick(p,null,0))==3,"non ore source block");
    Xcraft.LOGGER.info("STAGE5 PASS blocks: quartz 1/64, silk=1, Fortune III x3 samples={}, lapis x64={}, stone x3=3; legal stacks",fortune,lapis);
    mending(p,1,100,90,0); mending(p,3,100,70,0); mending(p,3,10,0,10);
    Xcraft.LOGGER.info("STAGE5 PASS Mending: 5-point orb x1 repairs10, x3 repairs30, damage10 repairs10 + XP10; no double scaling");
    liteminer(p);
    for(int n:new int[]{1,3,64}) { XcraftConfig.setOverride(Overrides.MOB,"wither",n); check(stars(p)==n,"wither stars x"+n); }
    Xcraft.LOGGER.info("STAGE5 PASS Wither custom death loot: nether stars=1/3/64; fixture invokes native custom-death-loot directly, no live boss tick");
    var split=new ArrayList<ItemStack>(); var tool=pick(p,Enchantments.MENDING,1); tool.setDamageValue(12); MultiplierUtil.multiply(tool,3,split::add);
    check(split.size()==3 && split.stream().allMatch(s->s.getCount()==1 && s.getDamageValue()==12),"unstackable components preserved");
    check(!net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.Commands.LEVEL_GAMEMASTERS).test(p.createCommandSourceStack()),"cheats remain disabled");
    Xcraft.LOGGER.info("STAGE5 ALL GAMEPLAY CHECKS PASSED assertions={}",assertions);
   } catch(Throwable e) { Xcraft.LOGGER.error("STAGE5 FAILED",e); }
   finally {
    for(String k:List.of("minecraft:nether_quartz_ore","minecraft:lapis_ore","minecraft:stone")) XcraftConfig.setOverride(Overrides.BLOCK,k,blocks.getOrDefault(k,0));
    XcraftConfig.setOverride(Overrides.MOB,"wither",mobs.getOrDefault("minecraft:wither",0)); XcraftConfig.set(Multiplier.XP,xp);
    Xcraft.LOGGER.info("STAGE5 RESTORED original configuration"); finished=true;
   }
  });
 }
 private static ItemStack pick(ServerPlayer p, net.minecraft.resources.ResourceKey<Enchantment> key,int n) {
  ItemStack s=new ItemStack(Items.DIAMOND_PICKAXE);
  if(key!=null)s.enchant(p.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key),n); return s;
 }
 private static int breakBlock(ServerPlayer p,Block block,Item expected,ItemStack tool) {
  var level=p.level(); BlockPos pos=p.blockPosition().above(6);
  for(int i=6;i<=30 && !level.getBlockState(pos).isAir();i++)pos=p.blockPosition().above(i);
  check(level.getBlockState(pos).isAir(),"safe empty position");
  ItemStack hand=p.getMainHandItem().copy(); var area=new AABB(pos).inflate(2);
  Set<UUID> items=new HashSet<>(), orbs=new HashSet<>();
  for(var v:level.getEntitiesOfClass(ItemEntity.class,area))items.add(v.getUUID());
  for(var v:level.getEntitiesOfClass(ExperienceOrb.class,area))orbs.add(v.getUUID());
  try {
   p.setItemInHand(InteractionHand.MAIN_HAND,tool); level.setBlockAndUpdate(pos,block.defaultBlockState());
   check(p.gameMode.destroyBlock(pos),"real block destruction"); int count=0;
   for(var v:level.getEntitiesOfClass(ItemEntity.class,area)) {if(items.contains(v.getUUID()))continue; check(v.getItem().getCount()<=v.getItem().getMaxStackSize(),"legal stack");check(v.getItem().is(expected),"expected loot");count+=v.getItem().getCount();v.discard();}
   return count;
  } finally { p.setItemInHand(InteractionHand.MAIN_HAND,hand);level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());for(var o:level.getEntitiesOfClass(ExperienceOrb.class,area))if(!orbs.contains(o.getUUID()))o.discard(); }
 }
 private static void mending(ServerPlayer p,int multiplier,int damage,int expectedDamage,int expectedXP) {
  int total=p.totalExperience,lvl=p.experienceLevel,delay=p.takeXpDelay;float progress=p.experienceProgress;
  Map<EquipmentSlot,ItemStack> equipment=new EnumMap<>(EquipmentSlot.class);ExperienceOrb orb=null;
  try {
   for(EquipmentSlot slot:new EquipmentSlot[]{EquipmentSlot.MAINHAND,EquipmentSlot.OFFHAND,EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET}){equipment.put(slot,p.getItemBySlot(slot).copy());p.setItemSlot(slot,ItemStack.EMPTY);}
   ItemStack tool=pick(p,Enchantments.MENDING,1);tool.setDamageValue(damage);p.setItemSlot(EquipmentSlot.MAINHAND,tool);
   XcraftConfig.set(Multiplier.XP,multiplier);p.takeXpDelay=0;orb=new ExperienceOrb(p.level(),p.getX(),p.getY(),p.getZ(),5);orb.playerTouch(p);
   check(tool.getDamageValue()==expectedDamage,"mending durability expected "+expectedDamage+" got "+tool.getDamageValue());check(p.totalExperience-total==expectedXP,"mending remaining XP expected "+expectedXP+" got "+(p.totalExperience-total));
  } finally {if(orb!=null)orb.discard();p.totalExperience=total;p.experienceLevel=lvl;p.experienceProgress=progress;p.takeXpDelay=delay;equipment.forEach(p::setItemSlot);}
 }
 @SuppressWarnings("unchecked") private static int stars(ServerPlayer p) {
  var level=p.level();
  class Fixture extends WitherBoss {
   Fixture(){super((EntityType<? extends WitherBoss>)(EntityType<?>)BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse("minecraft:wither")),level);}
   void drop(){super.dropCustomDeathLoot(level,level.damageSources().playerAttack(p),true);}
  }
  var boss=new Fixture();boss.setPos(p.getX(),p.getY()+8,p.getZ());var area=boss.getBoundingBox().inflate(3);Set<UUID> existing=new HashSet<>();
  for(var v:level.getEntitiesOfClass(ItemEntity.class,area))existing.add(v.getUUID());
  try {boss.drop();int count=0;for(var v:level.getEntitiesOfClass(ItemEntity.class,area)){if(existing.contains(v.getUUID()))continue;check(v.getItem().is(Items.NETHER_STAR),"star loot");check(v.getItem().getCount()<=64,"star legal stack");count+=v.getItem().getCount();v.discard();}return count;}
  finally{boss.discard();}
 }
 private static void liteminer(ServerPlayer p) throws Exception {
  if(!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("liteminer"))return;
  var api=Class.forName("com.iamkaf.liteminer.Liteminer"); Object instance=api.getField("instance").get(null);
  Object state=api.getMethod("getPlayerState",ServerPlayer.class).invoke(instance,p);
  boolean pressed=(boolean)state.getClass().getMethod("getKeymappingState").invoke(state);int shape=(int)state.getClass().getMethod("getShape").invoke(state);
  var level=p.level();BlockPos pos=p.blockPosition().above(10);var positions=List.of(pos,pos.east(),pos.east(2));
  check(positions.stream().allMatch(b->level.getBlockState(b).isAir()),"safe vein fixture");
  var hand=p.getMainHandItem().copy();var area=new AABB(pos).inflate(5);Set<UUID> existing=new HashSet<>(),orbs=new HashSet<>();
  for(var v:level.getEntitiesOfClass(ItemEntity.class,area))existing.add(v.getUUID());
  for(var v:level.getEntitiesOfClass(ExperienceOrb.class,area))orbs.add(v.getUUID());
  try {
   XcraftConfig.setOverride(Overrides.BLOCK,"nether_quartz_ore",64);p.setItemInHand(InteractionHand.MAIN_HAND,pick(p,null,0));
   for(var b:positions)level.setBlockAndUpdate(b,Blocks.NETHER_QUARTZ_ORE.defaultBlockState());
   api.getMethod("onKeymappingStateChange",ServerPlayer.class,boolean.class,int.class).invoke(instance,p,true,0);
   check(p.gameMode.destroyBlock(pos),"vein initial break");
   check(positions.stream().allMatch(b->level.getBlockState(b).isAir()),"vein removed three blocks");int count=0;
   for(var v:level.getEntitiesOfClass(ItemEntity.class,area)){if(existing.contains(v.getUUID()))continue;check(v.getItem().getCount()<=64,"vein legal stack");if(v.getItem().is(Items.QUARTZ))count+=v.getItem().getCount();v.discard();}
   check(count==192,"Liteminer 3 ore x64 must total192, got "+count);
   Xcraft.LOGGER.info("STAGE5 PASS Liteminer real connected 3-block vein x64 = 192 quartz; key state API + native break event");
  }finally{
   api.getMethod("onKeymappingStateChange",ServerPlayer.class,boolean.class,int.class).invoke(instance,p,pressed,shape);
   p.setItemInHand(InteractionHand.MAIN_HAND,hand);for(var b:positions)level.setBlockAndUpdate(b,Blocks.AIR.defaultBlockState());
   for(var v:level.getEntitiesOfClass(ExperienceOrb.class,area))if(!orbs.contains(v.getUUID()))v.discard();
  }
 }
 private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);assertions++;}
}
