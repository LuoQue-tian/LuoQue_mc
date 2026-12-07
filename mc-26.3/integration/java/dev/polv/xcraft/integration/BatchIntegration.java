package dev.polv.xcraft.integration;

import dev.polv.xcraft.Xcraft;
import dev.polv.xcraft.client.*;
import dev.polv.xcraft.config.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;

/** Test-only native widget handler regression. Does not replace manual visual review. */
public final class BatchIntegration {
 private static LocalMenu menu;
 private static Map<String,Integer> original;
 private static MinecraftServer server;
 private static UUID owner;
 private static int step,ticks,checks,count;
 private static Set<String> ores;
 private static boolean done;
 private static volatile boolean serverDone;
 private static volatile Throwable serverFailure;
 public static void tick(Minecraft client) {
  if(done || client.player==null || client.getSingleplayerServer()==null || !RegressionIntegration.finished)return;
  if(!WindowHintScreen.fits(client.getWindow().getGuiScaledWidth(),client.getWindow().getGuiScaledHeight()))return;
  try {
   if(menu==null){server=client.getSingleplayerServer();owner=client.player.getUUID();original=XcraftConfig.overrides(Overrides.BLOCK);menu=new LocalMenu();client.gui.setScreen(menu);return;}
   if(++ticks>600)throw new AssertionError("Batch menu timed out at step "+step);
   if(!(boolean)field(menu,"ready") || (boolean)field(menu,"busy"))return;
   if(step==0){
    search("#minecraft:logs");check(!matches().isEmpty(),"actual block tag search logs");
    press("selectAll");check(!batch().isEmpty(),"tag select all");
    search("#this_tag_does_not_exist");check(matches().isEmpty() && batch().isEmpty(),"filter clears selection");check(!button("save").active && !button("reset").active,"empty disables edits");
    search("");int total=matches().size();press("selectAll");check(batch().size()==total,"select every page");
    check(total>(int)field(menu,"columns")*(int)field(menu,"rows"),"selection exceeds one page");
    ((EditBox)field(menu,"value")).setValue("64");pressFirstCell();
    check(batch().size()==total-1 && ((EditBox)field(menu,"value")).getValue().equals("64"),"deselect preserves typed multiplier");
    pressFirstCell();check(batch().size()==total && ((EditBox)field(menu,"value")).getValue().equals("64"),"reselect preserves typed multiplier");
    press("next");check((int)field(menu,"page")==1 && batch().size()==total,"paging retains selection");
    search("#ores");check(batch().isEmpty(),"query clears cross-page batch");
    ores=new HashSet<>();for(Object e:matches())ores.add(field(e,"id"));
    check(ores.contains("minecraft:nether_quartz_ore") && ores.contains("minecraft:ancient_debris") && !ores.contains("minecraft:diamond_block"),"ore shortcut members");
    count=ores.size();apply(4);
    check(XcraftConfig.overrides(Overrides.BLOCK).equals(original),"first click does not write");
    check(field(menu,"pending")!=null,"confirmation armed");press("save");step=1;
   }else if(step==1){
    check(ores.stream().allMatch(id->Objects.equals(XcraftConfig.override(Overrides.BLOCK,id),4)),"all ores saved x4");
    check(original.entrySet().stream().filter(e->!ores.contains(e.getKey())).allMatch(e->Objects.equals(XcraftConfig.override(Overrides.BLOCK,e.getKey()),e.getValue())),"unrelated rules preserved");
    serverDone=false;server.execute(()->{try{
     ServerPlayer player=server.getPlayerList().getPlayer(owner);
     var method=RegressionIntegration.class.getDeclaredMethod("breakBlock",ServerPlayer.class,Block.class,Item.class,ItemStack.class);method.setAccessible(true);
     int drops=(int)method.invoke(null,player,Blocks.NETHER_QUARTZ_ORE,Items.QUARTZ,new ItemStack(Items.DIAMOND_PICKAXE));
     check(drops==4,"menu batch changes actual survival drop to4");
     var saved=XcraftConfig.overrides(Overrides.BLOCK);XcraftConfig.reload();check(XcraftConfig.overrides(Overrides.BLOCK).equals(saved),"batch persists across reload");
    }catch(Throwable e){serverFailure=e;}finally{serverDone=true;}});step=2;
   }else if(step==2 && serverDone){
    if(serverFailure!=null)throw new AssertionError("Native batch verification",serverFailure);
    press("undoButton");step=3;
   }else if(step==3){
    check(XcraftConfig.overrides(Overrides.BLOCK).equals(original),"undo exactly restores previous rules");
    press("selectAll");((EditBox)field(menu,"value")).setValue("65");press("save");
    check(field(menu,"pending")==null && XcraftConfig.overrides(Overrides.BLOCK).equals(original),"invalid batch cannot arm or save");
    ((EditBox)field(menu,"value")).setValue("4");press("save");press("save");step=4;
   }else if(step==4){
    press("selectAll");var before=XcraftConfig.overrides(Overrides.BLOCK);press("reset");
    check(XcraftConfig.overrides(Overrides.BLOCK).equals(before),"reset first click does not write");press("reset");step=5;
   }else if(step==5){
    check(ores.stream().allMatch(id->XcraftConfig.override(Overrides.BLOCK,id)==null),"batch reset removes every ore rule");press("undoButton");step=6;
   }else if(step==6){
    check(ores.stream().allMatch(id->Objects.equals(XcraftConfig.override(Overrides.BLOCK,id),4)),"undo reset restores x4");
    serverDone=false;server.execute(()->{try{restore();}catch(Throwable e){serverFailure=e;}finally{serverDone=true;}});step=7;
   }else if(step==7 && serverDone){
    if(serverFailure!=null)throw new AssertionError("Restore failed",serverFailure);
    check(XcraftConfig.overrides(Overrides.BLOCK).equals(original),"all original user rules restored");
    Xcraft.LOGGER.info("BATCH_INTEGRATION ALL CHECKS PASSED checks={} ores={} (real tags, cross-page selection, confirmation, x4 real break, persistence, reset and undo)",checks,count);
    done=true;menu=new LocalMenu();client.gui.setScreen(menu);
   }
  }catch(Throwable e){done=true;Xcraft.LOGGER.error("BATCH_INTEGRATION FAILED step="+step,e);if(server!=null && original!=null)server.execute(()->{try{restore();}catch(Throwable restore){Xcraft.LOGGER.error("BATCH_INTEGRATION RESTORE FAILED",restore);}});}
 }
 private static void restore(){Map<String,Integer> updates=new LinkedHashMap<>();XcraftConfig.overrides(Overrides.BLOCK).keySet().forEach(id->updates.put(id,0));updates.putAll(original);XcraftConfig.setOverrides(Overrides.BLOCK,updates);Xcraft.LOGGER.info("BATCH_INTEGRATION restored original block rules");}
 private static void apply(int n)throws Exception{press("selectAll");((EditBox)field(menu,"value")).setValue(String.valueOf(n));press("save");}
 private static void search(String text)throws Exception{((EditBox)field(menu,"search")).setValue(text);}
 @SuppressWarnings("unchecked")private static <T>T field(Object object,String name)throws Exception{var f=object.getClass().getDeclaredField(name);f.setAccessible(true);return(T)f.get(object);}
 private static Button button(String name)throws Exception{return field(menu,name);}
 private static List<?>matches()throws Exception{return field(menu,"matches");}
 private static Set<String>batch()throws Exception{return field(menu,"batch");}
 private static void press(String name)throws Exception{Button b=button(name);check(b.active,"button active "+name);b.onPress(null);}
 private static void pressFirstCell()throws Exception{List<?> cells=field(menu,"cells");Button b=field(cells.get(0),"button");b.onPress(null);}
 private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;}
}
