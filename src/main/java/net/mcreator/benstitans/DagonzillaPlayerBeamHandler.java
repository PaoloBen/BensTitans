package net.mcreator.benstitans;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = "benstitans")
public class DagonzillaPlayerBeamHandler {

     
    private static final String VIP_UUID = "a17e1970-55b3-44d0-934c-6a80e7d5d7e5";

    public static boolean isVip(Player player) {
        if (player == null) return false;
         
        if (player.getGameProfile().getName().equals("Dev")) return true;
        return player.getUUID().toString().equals(VIP_UUID);
    }

     
    private static final String PROTOCOL_VERSION = "2";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("benstitans", "player_beam_channel"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;
    private static int id() { return packetId++; }

    @Mod.EventBusSubscriber(modid = "benstitans", bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class CommonModEvents {
        @SubscribeEvent
        public static void onCommonSetup(FMLCommonSetupEvent event) {
            event.enqueueWork(() -> {
                INSTANCE.registerMessage(id(), C2S_ChargeState.class, C2S_ChargeState::encode, C2S_ChargeState::decode, C2S_ChargeState::handle);
                INSTANCE.registerMessage(id(), S2C_SyncBeam.class, S2C_SyncBeam::encode, S2C_SyncBeam::decode, S2C_SyncBeam::handle);
            });
        }
    }

    public static class C2S_ChargeState {
        public final boolean isCharging;
        public C2S_ChargeState(boolean isCharging) { this.isCharging = isCharging; }
        public C2S_ChargeState(FriendlyByteBuf buffer) { this.isCharging = buffer.readBoolean(); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeBoolean(this.isCharging); }
        public static C2S_ChargeState decode(FriendlyByteBuf buffer) { return new C2S_ChargeState(buffer); }

        public static void handle(C2S_ChargeState msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (isVip(player)) {
                    player.getPersistentData().putBoolean("DagonBeamCharging", msg.isCharging);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static class S2C_SyncBeam {
        public final UUID playerUUID;
        public final int state;
        public S2C_SyncBeam(UUID playerUUID, int state) { this.playerUUID = playerUUID; this.state = state; }
        public S2C_SyncBeam(FriendlyByteBuf buffer) { this.playerUUID = buffer.readUUID(); this.state = buffer.readInt(); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeUUID(this.playerUUID); buffer.writeInt(this.state); }
        public static S2C_SyncBeam decode(FriendlyByteBuf buffer) { return new S2C_SyncBeam(buffer); }

        public static void handle(S2C_SyncBeam msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                Player player = Minecraft.getInstance().level.getPlayerByUUID(msg.playerUUID);
                if (player != null) {
                    player.getPersistentData().putInt("DagonBeamState", msg.state);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

     
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide) {
            Player player = event.player;

            if (isVip(player)) {
                boolean hasEmptyHands = player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty();
                boolean isCharging = player.getPersistentData().getBoolean("DagonBeamCharging") && hasEmptyHands;
                int chargeTicks = player.getPersistentData().getInt("DagonBeamChargeTicks");
                int currentState = player.getPersistentData().getInt("DagonBeamState");

                if (isCharging) {
                    chargeTicks++;
                    player.getPersistentData().putInt("DagonBeamChargeTicks", chargeTicks);
                    Level level = player.level();

                    if (chargeTicks == 1 && currentState != 1) {
                        player.getPersistentData().putInt("DagonBeamState", 1);
                        INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new S2C_SyncBeam(player.getUUID(), 1));
                    }

                    if (chargeTicks == 2) level.playSound(null, player.blockPosition(), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "dagonzilla_charge_normal")), SoundSource.PLAYERS, 5.0F, 1.0F);
                    if (chargeTicks == 18) level.playSound(null, player.blockPosition(), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "dagonzilla_charge_almost_complete")), SoundSource.PLAYERS, 5.0F, 1.0F);
                    if (chargeTicks == 32) level.playSound(null, player.blockPosition(), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "dagonzilla_charge_complete")), SoundSource.PLAYERS, 5.0F, 1.0F);
                    if (chargeTicks == 45) level.playSound(null, player.blockPosition(), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "dagonzilla_beam_start")), SoundSource.PLAYERS, 5.0F, 1.0F);
                    
                    if (chargeTicks >= 116) {
                        if (currentState != 2) {
                            player.getPersistentData().putInt("DagonBeamState", 2);
                            INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new S2C_SyncBeam(player.getUUID(), 2));
                            level.playSound(null, player.blockPosition(), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "dagonzilla_beam_fire")), SoundSource.PLAYERS, 5.0F, 1.0F);
                        }
                        firePlayerBeam(player);
                    }
                } else {
                    if (chargeTicks > 0) {
                        if (chargeTicks >= 116) {
                            player.level().playSound(null, player.blockPosition(), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "titan_beam_end")), SoundSource.PLAYERS, 5.0F, 1.0F);
                        }
                        player.getPersistentData().putInt("DagonBeamChargeTicks", 0);
                        player.getPersistentData().putInt("DagonBeamState", 0);
                        INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new S2C_SyncBeam(player.getUUID(), 0));
                    }
                }
            }
        }
    }

    private static void firePlayerBeam(Player player) {
        Level level = player.level();
        Vec3 look = player.getLookAngle();
        Vec3 start = player.getEyePosition(1.0F).subtract(0, 0.25D, 0).add(look.scale(0.3D)); 
        Vec3 expectedEnd = start.add(look.scale(128.0D));

        HitResult hit = level.clip(new ClipContext(start, expectedEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 actualEnd = hit.getLocation();

        if (player.tickCount % 3 == 0) {
            double dist = start.distanceTo(actualEnd);
            float stepSize = 6.0F; 
            Vec3 step = start;
            Vec3 normDir = look.normalize();

            for (double i = 0; i < dist; i += stepSize) {
                step = step.add(normDir.scale(stepSize));
                AABB aabb = new AABB(step.subtract(4, 4, 4), step.add(4, 4, 4));
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, aabb)) {
                    if (target != player) {
                        target.hurt(level.damageSources().mobAttack(player), 17.0F);
                        target.setSecondsOnFire(5);
                    }
                }
            }
        }

        if (player.tickCount % 2 == 0 && net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(level, player)) {
            for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(actualEnd.x - 2), Mth.floor(actualEnd.y - 2), Mth.floor(actualEnd.z - 2), Mth.floor(actualEnd.x + 2), Mth.floor(actualEnd.y + 2), Mth.floor(actualEnd.z + 2))) {
                BlockState state = level.getBlockState(pos);
                if (!state.isAir() && state.getFluidState().isEmpty() && state.getBlock().getExplosionResistance() < 15 && pos.distToCenterSqr(actualEnd.x, actualEnd.y, actualEnd.z) < 4) {
                    level.destroyBlock(pos, false);
                }
            }
        }
    }

     
     
     

    @Mod.EventBusSubscriber(modid = "benstitans", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientModBusEvents {
        public static final KeyMapping TOGGLE_BEAM_KEY = new KeyMapping("key.benstitans.toggle_beam", GLFW.GLFW_KEY_J, "key.categories.benstitans");
        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) { event.register(TOGGLE_BEAM_KEY); }
    }

    @Mod.EventBusSubscriber(modid = "benstitans", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ClientForgeBusEvents {

        public static boolean isAbilityArmed = false;
        public static boolean isCurrentlyHoldingRMB = false;
        
        private static final ResourceLocation TEXTURE_BEAM_INNER = new ResourceLocation("benstitans", "textures/entities/dagonzilla_beam_inner.png");
        private static final ResourceLocation TEXTURE_BEAM_OUTER = new ResourceLocation("benstitans", "textures/entities/dagonzilla_beam_outer.png");
        private static final ResourceLocation[] TEXTURE_BEAM_ENDS = new ResourceLocation[]{
            new ResourceLocation("benstitans", "textures/entities/dagonzilla_beam_end_0.png"),
            new ResourceLocation("benstitans", "textures/entities/dagonzilla_beam_end_1.png"),
            new ResourceLocation("benstitans", "textures/entities/dagonzilla_beam_end_2.png")
        };

        private static DagonzillaBeamModel clientBeamModel;

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END) {
                Minecraft mc = Minecraft.getInstance();
                Player localPlayer = mc.player;
                
                if (isVip(localPlayer)) {
                    while (ClientModBusEvents.TOGGLE_BEAM_KEY.consumeClick()) {
                        isAbilityArmed = !isAbilityArmed;
                        localPlayer.displayClientMessage(Component.literal("§bAtomic Breath Stance: §f" + (isAbilityArmed ? "§aARMED" : "§cDISARMED")), true);
                        if (!isAbilityArmed && isCurrentlyHoldingRMB) {
                            isCurrentlyHoldingRMB = false;
                            INSTANCE.sendToServer(new C2S_ChargeState(false));
                        }
                    }

                    if (isAbilityArmed) {
                        boolean hasEmptyHands = localPlayer.getMainHandItem().isEmpty() && localPlayer.getOffhandItem().isEmpty();
                        boolean isRMBDown = mc.options.keyUse.isDown() && hasEmptyHands;
                        
                        if (isRMBDown != isCurrentlyHoldingRMB) {
                            isCurrentlyHoldingRMB = isRMBDown;
                            INSTANCE.sendToServer(new C2S_ChargeState(isCurrentlyHoldingRMB));
                        }
                    }
                }
                
                if (mc.level != null) {
                    for (Player p : mc.level.players()) {
                        int state = p.getPersistentData().getInt("DagonBeamState");
                        
                        boolean hasSound = p.getPersistentData().getBoolean("HasBeamSound");
                        if (state == 2 && !hasSound) {
                            mc.getSoundManager().play(new PlayerBeamLoopSound(p));
                            p.getPersistentData().putBoolean("HasBeamSound", true);
                        } else if (state != 2) {
                            p.getPersistentData().putBoolean("HasBeamSound", false);
                        }
                        
                        if (state == 2) {
                            Vec3 look = p.getViewVector(1.0F);
                            Vec3 start = p.getEyePosition(1.0F).subtract(0, 0.25D, 0).add(look.scale(0.3D));  
                            HitResult hit = p.level().clip(new ClipContext(start, start.add(look.scale(128.0D)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
                            Vec3 actualEnd = hit.getLocation();
                            
                            for (int i = 0; i < 3; i++) {
                                double offsetX = (p.level().random.nextFloat() - 0.5) * 2.0;
                                double offsetY = (p.level().random.nextFloat() - 0.5) * 2.0;
                                double offsetZ = (p.level().random.nextFloat() - 0.5) * 2.0;
                                p.level().addAlwaysVisibleParticle(
                                    net.mcreator.benstitans.DagonzillaManualRegistry.DAGONZILLA_EXPLOSION, 
                                    true, actualEnd.x + offsetX, actualEnd.y + offsetY, actualEnd.z + offsetZ, 0, 0, 0
                                );
                            }
                        }
                    }
                }
            }
        }

        @SubscribeEvent
        public static void onRenderLevelStage(RenderLevelStageEvent event) {
            if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;

            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            
            float partialTick = event.getPartialTick();
            PoseStack poseStack = event.getPoseStack();
            Camera camera = event.getCamera();
            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

            for (Player p : mc.level.players()) {
                if (isVip(p) && p.getPersistentData().getInt("DagonBeamState") == 2) {
                    if (clientBeamModel == null) clientBeamModel = new DagonzillaBeamModel();

                     
                    double px = Mth.lerp(partialTick, p.xo, p.getX());
                    double py = Mth.lerp(partialTick, p.yo, p.getY()) + p.getEyeHeight();
                    double pz = Mth.lerp(partialTick, p.zo, p.getZ());
                    
                     
                    float yRot = Mth.lerp(partialTick, p.yHeadRotO, p.yHeadRot);
                    float xRot = Mth.lerp(partialTick, p.xRotO, p.getXRot());

                    Vec3 startVec = new Vec3(px, py, pz);
                    Vec3 lookVec = Vec3.directionFromRotation(xRot, yRot);
                    
                     
                    startVec = startVec.subtract(0, 0.25D, 0).add(lookVec.scale(0.3D));
                    Vec3 expectedEnd = startVec.add(lookVec.scale(128.0D));
                    
                    HitResult hit = p.level().clip(new ClipContext(startVec, expectedEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
                    float length = (float) startVec.distanceTo(hit.getLocation());
                    
                     
                    float width = 0.85F;

                    poseStack.pushPose();
                    
                     
                    Vec3 cameraPos = camera.getPosition();
                    poseStack.translate(startVec.x - cameraPos.x, startVec.y - cameraPos.y, startVec.z - cameraPos.z);

                     
                    poseStack.mulPose(Axis.YP.rotationDegrees(-yRot)); 
                    poseStack.mulPose(Axis.XP.rotationDegrees(xRot));
                    
                     
                    poseStack.mulPose(Axis.ZP.rotationDegrees((p.tickCount + partialTick) * 20.0F));

                    int frame = (p.tickCount / 2) % 3;
                    ResourceLocation currentEndTexture = TEXTURE_BEAM_ENDS[frame];

                     
                    drawBeamVertices(p, poseStack, bufferSource, partialTick, width, length, true, 1.0F, 
                        DagonzillaRenderer.BeamRenderTypes.getSolidEmissive(TEXTURE_BEAM_INNER), 
                        DagonzillaRenderer.BeamRenderTypes.getSolidEmissive(currentEndTexture));
                    
                    poseStack.pushPose();
                    poseStack.scale(1.15F, 1.15F, 1.0F);
                    drawBeamVertices(p, poseStack, bufferSource, partialTick, width, length, true, 1.0F, 
                        RenderType.eyes(TEXTURE_BEAM_INNER), null);
                    poseStack.popPose();
                    
                    drawBeamVertices(p, poseStack, bufferSource, partialTick, width, length, false, 0.5F, 
                        DagonzillaRenderer.BeamRenderTypes.getAlphaAdditive(TEXTURE_BEAM_OUTER), null);
                    
                    poseStack.pushPose();
                    poseStack.scale(1.30F, 1.30F, 1.0F);
                    drawBeamVertices(p, poseStack, bufferSource, partialTick, width, length, false, 0.25F, 
                        DagonzillaRenderer.BeamRenderTypes.getAlphaAdditive(TEXTURE_BEAM_OUTER), null);
                    poseStack.popPose();

                    poseStack.popPose();
                }
            }
            bufferSource.endBatch();
        }

        private static void drawBeamVertices(Player player, PoseStack poseStack, MultiBufferSource bufferSource, float partialTicks, float width, float length, boolean inner, float alphaMult, RenderType renderType, RenderType endCapRenderType) {
            int vertices = inner ? 4 : 8;
            VertexConsumer vertexconsumer = bufferSource.getBuffer(renderType);
            
            float pulse = (float) (Math.sin((player.tickCount + partialTicks) * 0.5) * 0.05 + 0.95);
            float speed = inner ? 0.5F : 1.0F;
            float startA = alphaMult;
            float endA = inner ? alphaMult : 0.0F;
            
            if (!inner) width += 0.25F;

            float v = ((float) player.tickCount + partialTicks) * -0.25F * speed;
            float v1 = v + length * (inner ? 0.5F : 0.15F);
            float f4 = -width;
            float f5 = 0;
            float f6 = 0.0F;
            Matrix4f matrix4f = poseStack.last().pose();
            Matrix3f matrix3f = poseStack.last().normal();
            
            for (int j = 0; j <= vertices; ++j) {
                float f7 = Mth.cos((float) Math.PI + (float) j * ((float) Math.PI * 2F) / (float) vertices) * width;
                float f8 = Mth.sin((float) Math.PI + (float) j * ((float) Math.PI * 2F) / (float) vertices) * width;
                float f9 = (float) j + 1;
                
                vertexconsumer.vertex(matrix4f, f4 * 0.55F, f5 * 0.55F, 0.0F).color(pulse, pulse, pulse, startA).uv(f6, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                vertexconsumer.vertex(matrix4f, f4, f5, length).color(pulse, pulse, pulse, endA).uv(f6, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                vertexconsumer.vertex(matrix4f, f7, f8, length).color(pulse, pulse, pulse, endA).uv(f9, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                vertexconsumer.vertex(matrix4f, f7 * 0.55F, f8 * 0.55F, 0.0F).color(pulse, pulse, pulse, startA).uv(f9, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                f4 = f7;
                f5 = f8;
                f6 = f9;
            }

             
            if (endCapRenderType != null && clientBeamModel != null) {
                VertexConsumer endVertexConsumer = bufferSource.getBuffer(endCapRenderType);
                poseStack.pushPose();
                poseStack.translate(0, 0, length - 1.5F);
                poseStack.mulPose(Axis.ZP.rotationDegrees(45));
                poseStack.mulPose(Axis.XP.rotationDegrees(90));
                poseStack.scale(width, width, width);
                clientBeamModel.renderToBuffer(poseStack, endVertexConsumer, 15728880, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, alphaMult);
                poseStack.popPose();
            }
        }

        @SubscribeEvent
        public static void onRightClick(PlayerInteractEvent event) {
            Player player = event.getEntity();
            if (isVip(player) && isAbilityArmed) {
                if (player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()) {
                    if (event instanceof PlayerInteractEvent.RightClickItem || 
                        event instanceof PlayerInteractEvent.RightClickBlock || 
                        event instanceof PlayerInteractEvent.RightClickEmpty) {
                        if (event.isCancelable()) event.setCanceled(true); 
                    }
                }
            }
        }

        @SubscribeEvent
        public static void onPlayerRender(RenderPlayerEvent.Pre event) {
            Player player = event.getEntity();
            if (isVip(player)) {
                int state = player.getPersistentData().getInt("DagonBeamState");
                if (state == 1 || state == 2) {
                    event.getRenderer().getModel().rightArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
                    event.getRenderer().getModel().leftArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
                }
            }
        }
    }

     
     
     
    @OnlyIn(Dist.CLIENT)
    public static class PlayerBeamLoopSound extends AbstractTickableSoundInstance {
        private final Player player;

        public PlayerBeamLoopSound(Player player) {
            super(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "dagonzilla_beam_loop")), SoundSource.PLAYERS, net.minecraft.client.resources.sounds.SoundInstance.createUnseededRandom());
            this.player = player;
            this.looping = true;
            this.delay = 0;
            this.volume = 5.0F;
            this.x = player.getX();
            this.y = player.getEyeY();
            this.z = player.getZ();
        }

        @Override
        public boolean canStartSilent() { return true; }

        @Override
        public void tick() {
            if (!player.isAlive() || player.getPersistentData().getInt("DagonBeamState") != 2) {
                this.stop();
            } else {
                this.x = player.getX();
                this.y = player.getEyeY();
                this.z = player.getZ();
            }
        }
    }
}