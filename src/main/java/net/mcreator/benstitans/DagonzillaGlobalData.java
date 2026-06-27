package net.mcreator.benstitans;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.UUID;

public class DagonzillaGlobalData extends SavedData {
    public UUID activeTitanUUID = null;
    public String activeDimension = "";  
    public CompoundTag savedTitanData = new CompoundTag();

    public static DagonzillaGlobalData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
            DagonzillaGlobalData::load,
            DagonzillaGlobalData::new,
            "dagonzilla_global_state"
        );
    }

    public DagonzillaGlobalData() {}

    public static DagonzillaGlobalData load(CompoundTag tag) {
        DagonzillaGlobalData data = new DagonzillaGlobalData();
        if (tag.hasUUID("ActiveUUID")) data.activeTitanUUID = tag.getUUID("ActiveUUID");
        if (tag.contains("ActiveDim")) data.activeDimension = tag.getString("ActiveDim");
        if (tag.contains("TitanData")) data.savedTitanData = tag.getCompound("TitanData");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        if (activeTitanUUID != null) tag.putUUID("ActiveUUID", activeTitanUUID);
        tag.putString("ActiveDim", activeDimension);
        tag.put("TitanData", savedTitanData);
        return tag;
    }
}