package net.mcreator.benstitans;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = "benstitans", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DagonzillaCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("benstitans")
            .requires(source -> source.hasPermission(2))  
            .then(Commands.literal("setnuclearstacks")
                .then(Commands.argument("amount", IntegerArgumentType.integer(0, 3))
                    .executes(context -> {
                        CommandSourceStack source = context.getSource();
                        int amount = IntegerArgumentType.getInteger(context, "amount");
                        Vec3 pos = source.getPosition();
                        
                         
                        AABB searchBox = new AABB(pos.x - 128, pos.y - 128, pos.z - 128, pos.x + 128, pos.y + 128, pos.z + 128);
                        List<DagonzillaEntity> entities = source.getLevel().getEntitiesOfClass(DagonzillaEntity.class, searchBox);
                        
                        if (entities.isEmpty()) {
                            source.sendFailure(Component.literal("No Dagonzilla found within 128 blocks!"));
                            return 0;
                        }
                        
                         
                        entities.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(pos)));
                        DagonzillaEntity nearestDagon = entities.get(0);
                        
                         
                        nearestDagon.setNuclearStacks(amount);
                        
                        source.sendSuccess(() -> Component.literal("Successfully set nearest Dagonzilla's thermonuclear stacks to " + amount + "/3."), true);
                        return 1;
                    })
                )
            )
             
            .then(Commands.literal("setevolved")
                .then(Commands.argument("unlocked", BoolArgumentType.bool())
                    .executes(context -> {
                        boolean unlocked = BoolArgumentType.getBool(context, "unlocked");
                        CommandSourceStack source = context.getSource();
                        
                         
                        net.minecraft.server.level.ServerLevel serverLevel = source.getLevel();
                        DagonzillaGlobalData globalData = DagonzillaGlobalData.get(serverLevel);
                        globalData.savedTitanData.putBoolean("EvolvedUnlocked", unlocked);
                        globalData.setDirty();
                        
                        source.sendSuccess(() -> Component.literal("Successfully set global Evolved Dagonzilla unlock state to: " + unlocked), true);
                        return 1;
                    })
                )
            )
        );
    }
}