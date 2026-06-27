package net.mcreator.benstitans;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.Random;

@Mod.EventBusSubscriber(modid = "benstitans", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TitanSummonEventHandler {

    @SubscribeEvent
    public static void onPetTargetTitan(LivingChangeTargetEvent event) {
         
        if (event.getNewTarget() instanceof DagonzillaEntity titan) {
            if (titan.isProtectedAlly(event.getEntity())) {
                event.setCanceled(true); 
            }
        }
    }

    @SubscribeEvent
    public static void onJukeboxPlay(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide) return;

        BlockPos pos = event.getPos();
        if (event.getLevel().getBlockState(pos).is(Blocks.JUKEBOX) && !event.getLevel().getBlockState(pos).getValue(JukeboxBlock.HAS_RECORD)) {
            
            if (event.getItemStack().getItem() == ForgeRegistries.ITEMS.getValue(new ResourceLocation("benstitans", "titans_call"))) {
                
                ServerLevel serverLevel = (ServerLevel) event.getLevel();
                DagonzillaGlobalData globalData = DagonzillaGlobalData.get(serverLevel);
                String currentDim = serverLevel.dimension().location().toString();

                boolean titanExistsLocally = false;
                for (Entity e : serverLevel.getAllEntities()) {
                    if (e instanceof TitanSummonerEntity summoner && !summoner.isDespawnMode()) {
                        titanExistsLocally = true; break;
                    }
                     
                    if (e instanceof DagonzillaEvolvedEntity dagonzilla) {
                        if (dagonzilla.getPersistentData().getBoolean("IsOfficialTitan")) {
                            titanExistsLocally = true; break;
                        }
                    }
                     
                    if (e instanceof DagonzillaEntity dagonzilla) {
                        if (dagonzilla.getPersistentData().getBoolean("IsOfficialTitan")) {
                            titanExistsLocally = true; break;
                        }
                    }
                }

                boolean titanExistsUnloaded = currentDim.equals(globalData.activeDimension);

                if (titanExistsLocally || titanExistsUnloaded) {
                    if (event.getEntity() != null) {
                        event.getEntity().displayClientMessage(net.minecraft.network.chat.Component.literal("§cDagonzilla has already been deployed elsewhere."), true);
                    }
                    event.setCanceled(true); 
                    return;
                }

                globalData.activeDimension = currentDim;
                globalData.setDirty();

                Random rand = new Random();
                int targetX = pos.getX() + (rand.nextInt(49) - 24); 
                int targetZ = pos.getZ() + (rand.nextInt(49) - 24);
                int targetY = pos.getY() + 15; 
                boolean isInverted = false;
                
                if (event.getLevel().dimension() == Level.END) {
                    targetX = 100;
                    targetZ = 0;
                    targetY = 60; 
                    
                    BlockPos.MutableBlockPos scanPos = new BlockPos.MutableBlockPos(targetX, targetY, targetZ);
                    boolean foundPlatform = false;
                    while (scanPos.getY() > 0) {
                        BlockState state = event.getLevel().getBlockState(scanPos);
                        if (state.blocksMotion() && state.getFluidState().isEmpty()) {
                            targetY = scanPos.getY() + 1; 
                            foundPlatform = true;
                            break;
                        }
                        scanPos.move(net.minecraft.core.Direction.DOWN);
                    }
                    if (!foundPlatform) targetY = 50; 
                } 
                else if (event.getLevel().dimension() == Level.NETHER) {
                    isInverted = true;
                    
                    BlockPos.MutableBlockPos scanPos = new BlockPos.MutableBlockPos(targetX, pos.getY(), targetZ);
                    
                    if (event.getLevel().getBlockState(scanPos).blocksMotion()) {
                        targetX = pos.getX();
                        targetZ = pos.getZ();
                        scanPos.set(targetX, pos.getY(), targetZ);
                    }

                    boolean foundCeiling = false;
                    while (scanPos.getY() < 120) {
                        BlockState state = event.getLevel().getBlockState(scanPos);
                        if (state.blocksMotion() && state.getFluidState().isEmpty()) {
                            targetY = scanPos.getY() - 1; 
                            foundCeiling = true;
                            break;
                        }
                        scanPos.move(net.minecraft.core.Direction.UP);
                    }
                    if (!foundCeiling) targetY = 115;
                    
                     
                     
                     
                    if (targetY < pos.getY() + 15) {
                        targetY = 115;
                    }
                } 
                else {
                    int surfaceY = event.getLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, targetX, targetZ);
                    targetY = Math.max(surfaceY + 15, pos.getY() + 15);
                    
                    BlockPos.MutableBlockPos scanPos = new BlockPos.MutableBlockPos(targetX, targetY, targetZ);
                    boolean foundGround = false;
                    
                    while (scanPos.getY() > event.getLevel().getMinBuildHeight()) {
                        BlockState state = event.getLevel().getBlockState(scanPos);
                        if (state.blocksMotion() && state.getFluidState().isEmpty()) {
                            targetY = scanPos.getY() + 1; 
                            foundGround = true;
                            break;
                        }
                        scanPos.move(net.minecraft.core.Direction.DOWN);
                    }
                    
                    if (!foundGround) {
                        targetY = (surfaceY <= event.getLevel().getMinBuildHeight()) ? pos.getY() : surfaceY;
                    }
                }
                
                TitanSummonerEntity summoner = new TitanSummonerEntity(DagonzillaEvolvedRegistry.TITAN_SUMMONER, event.getLevel());
                summoner.setPos(targetX + 0.5, targetY, targetZ + 0.5);
                summoner.summonerUUID = event.getEntity().getUUID(); 
                summoner.setInverted(isInverted); 
                
                 
                boolean isEvolvedUnlocked = globalData.savedTitanData.getBoolean("EvolvedUnlocked");
                summoner.setIsEvolved(isEvolvedUnlocked);
                
                summoner.jukeboxPos = pos; 
                
                event.getLevel().addFreshEntity(summoner);
            }
        }
    }
}