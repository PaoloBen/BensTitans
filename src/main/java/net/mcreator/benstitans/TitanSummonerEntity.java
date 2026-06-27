package net.mcreator.benstitans;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;

public class TitanSummonerEntity extends Entity {

    private java.util.UUID spawnedTitanUUID = null;
    public java.util.UUID summonerUUID = null; 
    public BlockPos jukeboxPos = null; 
    
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DESPAWN_MODE = net.minecraft.network.syncher.SynchedEntityData.defineId(TitanSummonerEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> INVERTED = net.minecraft.network.syncher.SynchedEntityData.defineId(TitanSummonerEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
     
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> IS_EVOLVED = net.minecraft.network.syncher.SynchedEntityData.defineId(TitanSummonerEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    public TitanSummonerEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override 
    protected void defineSynchedData() {
        this.entityData.define(DESPAWN_MODE, false);
        this.entityData.define(INVERTED, false);
        this.entityData.define(IS_EVOLVED, false);
    }
    
    public boolean isDespawnMode() { return this.entityData.get(DESPAWN_MODE); }
    public void setDespawnMode(boolean mode) { this.entityData.set(DESPAWN_MODE, mode); }

    public boolean isInverted() { return this.entityData.get(INVERTED); }
    public void setInverted(boolean mode) { this.entityData.set(INVERTED, mode); }

    public boolean isEvolved() { return this.entityData.get(IS_EVOLVED); }
    public void setIsEvolved(boolean mode) { this.entityData.set(IS_EVOLVED, mode); }

    @Override 
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.summonerUUID != null) tag.putUUID("SummonerUUID", this.summonerUUID);
        tag.putBoolean("DespawnMode", this.isDespawnMode());
        tag.putBoolean("Inverted", this.isInverted());
        tag.putBoolean("IsEvolved", this.isEvolved());
        if (this.jukeboxPos != null) tag.putLong("JukeboxPos", this.jukeboxPos.asLong());
    }

    @Override 
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("SummonerUUID")) this.summonerUUID = tag.getUUID("SummonerUUID");
        this.setDespawnMode(tag.getBoolean("DespawnMode"));
        this.setInverted(tag.getBoolean("Inverted"));
        this.setIsEvolved(tag.getBoolean("IsEvolved"));
        if (tag.contains("JukeboxPos")) this.jukeboxPos = BlockPos.of(tag.getLong("JukeboxPos"));
    }

     
    private void handlePrematureEjection() {
        if (!this.level().isClientSide && this.jukeboxPos != null) {
            
            this.level().levelEvent(1010, this.jukeboxPos, 0);

            net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(this.jukeboxPos).inflate(3.0D);
            boolean foundDisc = false;
            
            for (net.minecraft.world.entity.item.ItemEntity item : this.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) {
                if (item.getItem().getItem() == ForgeRegistries.ITEMS.getValue(new ResourceLocation("benstitans", "titans_call"))) {
                    item.discard(); 
                    foundDisc = true;
                }
            }
            
            if (foundDisc) {
                int fragments = 2 + this.level().random.nextInt(4); 
                for (int i = 0; i < fragments; i++) {
                    net.minecraft.world.entity.item.ItemEntity frag = new net.minecraft.world.entity.item.ItemEntity(
                        this.level(), 
                        this.jukeboxPos.getX() + 0.5D, 
                        this.jukeboxPos.getY() + 1.1D, 
                        this.jukeboxPos.getZ() + 0.5D, 
                        new net.minecraft.world.item.ItemStack(DagonzillaEvolvedRegistry.DISC_FRAGMENT_ORCA)
                    );
                    frag.setDefaultPickUpDelay();
                    frag.setDeltaMovement(
                        (this.level().random.nextFloat() - 0.5F) * 0.15F, 
                        0.15F, 
                        (this.level().random.nextFloat() - 0.5F) * 0.15F
                    );
                    this.level().addFreshEntity(frag);
                }
                this.level().playSound(null, this.jukeboxPos, net.minecraft.sounds.SoundEvents.ITEM_BREAK, SoundSource.RECORDS, 1.0F, 1.0F);
            }

             
             
            if (this.tickCount < 200) {
                if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    DagonzillaGlobalData globalData = DagonzillaGlobalData.get(serverLevel);
                    if (serverLevel.dimension().location().toString().equals(globalData.activeDimension)) {
                        globalData.activeDimension = "";
                        globalData.setDirty();
                    }
                }
                this.discard();
            } else {
                 
                 
                this.jukeboxPos = null;
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        
        if (this.isDespawnMode()) {
            if (!this.level().isClientSide && this.tickCount > 100) this.discard();
            return;
        }

        if (!this.level().isClientSide) {
            
            if (this.tickCount < 316 && this.jukeboxPos != null) {
                BlockState state = this.level().getBlockState(this.jukeboxPos);
                if (!state.is(net.minecraft.world.level.block.Blocks.JUKEBOX) || !state.getValue(net.minecraft.world.level.block.JukeboxBlock.HAS_RECORD)) {
                    this.handlePrematureEjection();
                    if (this.isRemoved()) return;  
                }
            }

            if (this.tickCount == 200) {
                 
                String soundName = this.isEvolved() ? "evolved_beam_fire" : "dagonzilla_beam_fire";
                this.level().playSound(null, this.blockPosition(), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", soundName)), SoundSource.HOSTILE, 15.0F, 1.0F);
            }

            if (this.tickCount >= 200 && this.tickCount <= 230) {
                int radius = 4;
                int blocksPerTick = 13;
                int startY, endY;
                
                if (this.isInverted()) {
                    startY = Mth.floor(this.getY()) - ((this.tickCount - 200) * blocksPerTick);
                    endY = startY - blocksPerTick;
                } else {
                    startY = Mth.floor(this.getY()) + ((this.tickCount - 200) * blocksPerTick);
                    endY = startY + blocksPerTick;
                }
                
                int lowY = Math.min(startY, endY);
                int highY = Math.max(startY, endY);
                
                for (int y = lowY; y < highY; y++) {
                    if (y > this.level().getMaxBuildHeight() || y < this.level().getMinBuildHeight()) continue;
                    
                    for (int x = -radius; x <= radius; x++) {
                        for (int z = -radius; z <= radius; z++) {
                            if (x * x + z * z <= radius * radius) {
                                BlockPos targetPos = new BlockPos(Mth.floor(this.getX()) + x, y, Mth.floor(this.getZ()) + z);
                                BlockState state = this.level().getBlockState(targetPos);
                                
                                if (!state.isAir() && state.getFluidState().isEmpty() && state.blocksMotion() && state.getBlock().getExplosionResistance() < 15.0F) {
                                    this.level().destroyBlock(targetPos, false);
                                }
                            }
                        }
                    }
                }
            }

            if (this.tickCount == 316) {
                
                if (this.jukeboxPos != null) {
                    BlockState state = this.level().getBlockState(this.jukeboxPos);
                    
                    if (state.is(net.minecraft.world.level.block.Blocks.JUKEBOX) && state.getValue(net.minecraft.world.level.block.JukeboxBlock.HAS_RECORD)) {
                        this.level().levelEvent(1010, this.jukeboxPos, 0);
                        this.level().setBlock(this.jukeboxPos, state.setValue(net.minecraft.world.level.block.JukeboxBlock.HAS_RECORD, false), 3);
                        
                        net.minecraft.world.level.block.entity.BlockEntity be = this.level().getBlockEntity(this.jukeboxPos);
                        if (be instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity jbe) {
                            jbe.clearContent();
                        }
                        
                        int fragments = 2 + this.level().random.nextInt(4); 
                        for (int i = 0; i < fragments; i++) {
                            net.minecraft.world.entity.item.ItemEntity itemEntity = new net.minecraft.world.entity.item.ItemEntity(
                                this.level(), 
                                this.jukeboxPos.getX() + 0.5D, 
                                this.jukeboxPos.getY() + 1.1D, 
                                this.jukeboxPos.getZ() + 0.5D, 
                                new net.minecraft.world.item.ItemStack(DagonzillaEvolvedRegistry.DISC_FRAGMENT_ORCA)
                            );
                            itemEntity.setDefaultPickUpDelay();
                            
                            itemEntity.setDeltaMovement(
                                (this.level().random.nextFloat() - 0.5F) * 0.15F, 
                                0.15F, 
                                (this.level().random.nextFloat() - 0.5F) * 0.15F
                            );
                            this.level().addFreshEntity(itemEntity);
                        }
                        
                        this.level().playSound(null, this.jukeboxPos, net.minecraft.sounds.SoundEvents.ITEM_BREAK, SoundSource.RECORDS, 1.0F, 1.0F);
                    }
                }

                if (this.isEvolved()) {
                    DagonzillaEvolvedEntity dagonzilla = DagonzillaEvolvedRegistry.DAGONZILLAEVOLVED.create(this.level());
                    if (dagonzilla != null) {
                        if (this.isInverted()) {
                            dagonzilla.setPos(this.getX(), this.getY() - 4, this.getZ());
                        } else {
                            dagonzilla.setPos(this.getX(), this.getY() - 12, this.getZ());
                            dagonzilla.startAscension(80); 
                        }
                        dagonzilla.setAnimation(DagonzillaEvolvedEntity.ANIMATION_ROAR_1);
                        if (this.summonerUUID != null) dagonzilla.setSummoner(this.summonerUUID); 
                        dagonzilla.getPersistentData().putBoolean("IsOfficialTitan", true);
                        this.level().addFreshEntity(dagonzilla);
                        this.spawnedTitanUUID = dagonzilla.getUUID();
                    }
                } else {
                    DagonzillaEntity dagonzilla = DagonzillaRegistry.DAGONZILLA.create(this.level());
                    if (dagonzilla != null) {
                        if (this.isInverted()) {
                            dagonzilla.setPos(this.getX(), this.getY() - 4, this.getZ());
                        } else {
                            dagonzilla.setPos(this.getX(), this.getY() - 12, this.getZ());
                            dagonzilla.startAscension(80); 
                        }
                        dagonzilla.setAnimation(DagonzillaEntity.ANIMATION_ROAR_1);
                        if (this.summonerUUID != null) dagonzilla.setSummoner(this.summonerUUID); 
                        dagonzilla.getPersistentData().putBoolean("IsOfficialTitan", true);
                        this.level().addFreshEntity(dagonzilla);
                        this.spawnedTitanUUID = dagonzilla.getUUID();
                    }
                }
            }

             
            if (this.tickCount == 402 && this.spawnedTitanUUID != null) {
                if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    Entity entity = serverLevel.getEntity(this.spawnedTitanUUID);
                     
                    if (this.isEvolved() && entity instanceof DagonzillaEvolvedEntity titan) {
                        titan.setAnimation(DagonzillaEvolvedEntity.ANIMATION_ROAR_2);
                    } else if (!this.isEvolved() && entity instanceof DagonzillaEntity titan) {
                        titan.setAnimation(DagonzillaEntity.ANIMATION_ROAR_2);
                    }
                }
            }

             
            if (this.tickCount > 520) {
                this.discard();
            }
            
        } else {
            if (this.tickCount == 200) {
                net.minecraft.client.Minecraft.getInstance().getSoundManager().play(new TitanSummonerBeamSound(this));
            }
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}