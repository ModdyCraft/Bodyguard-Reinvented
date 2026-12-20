package org.moddy.bodyguard.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.moddy.bodyguard.BodyguardConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Persists active bodyguard ownership across chunks and dimensions so the per-player
 * bodyguard limit cannot be bypassed by leaving chunks unloaded or changing dimensions.
 */
public class BodyguardTrackerData extends SavedData {

    private static final Codec<Map<UUID, List<UUID>>> MAP_CODEC =
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.STRING_CODEC.listOf());

    public static final Codec<BodyguardTrackerData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    MAP_CODEC.optionalFieldOf("owners", Map.of()).forGetter(BodyguardTrackerData::encodeMap)
            ).apply(instance, BodyguardTrackerData::new)
    );

    public static final SavedDataType<BodyguardTrackerData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(BodyguardConstants.MODID, "bodyguard_tracker"),
            BodyguardTrackerData::new,
            CODEC,
            null
    );

    private final Map<UUID, Set<UUID>> ownerToBodyguards = new HashMap<>();

    public BodyguardTrackerData() {
    }

    private BodyguardTrackerData(Map<UUID, List<UUID>> encoded) {
        encoded.forEach((owner, ids) -> {
            if (!ids.isEmpty()) {
                this.ownerToBodyguards.put(owner, new HashSet<>(ids));
            }
        });
    }

    private Map<UUID, List<UUID>> encodeMap() {
        Map<UUID, List<UUID>> encoded = new HashMap<>();
        this.ownerToBodyguards.forEach((owner, ids) -> {
            if (!ids.isEmpty()) {
                encoded.put(owner, new ArrayList<>(ids));
            }
        });
        return encoded;
    }

    public static BodyguardTrackerData get(ServerLevel level) {
        return level.getServer().getDataStorage().computeIfAbsent(TYPE);
    }

    public void register(UUID ownerId, UUID bodyguardId) {
        Set<UUID> owned = this.ownerToBodyguards.computeIfAbsent(ownerId, id -> new HashSet<>());
        if (owned.add(bodyguardId)) {
            this.setDirty();
        }
    }

    public void unregister(UUID ownerId, UUID bodyguardId) {
        Set<UUID> owned = this.ownerToBodyguards.get(ownerId);
        if (owned != null && owned.remove(bodyguardId)) {
            if (owned.isEmpty()) {
                this.ownerToBodyguards.remove(ownerId);
            }
            this.setDirty();
        }
    }

    public void unregister(UUID bodyguardId) {
        boolean changed = false;
        Iterator<Map.Entry<UUID, Set<UUID>>> iterator = this.ownerToBodyguards.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Set<UUID>> entry = iterator.next();
            if (entry.getValue().remove(bodyguardId)) {
                changed = true;
                if (entry.getValue().isEmpty()) {
                    iterator.remove();
                }
            }
        }
        if (changed) {
            this.setDirty();
        }
    }

    public int getActiveCount(ServerLevel level, UUID ownerId) {
        Set<UUID> owned = this.ownerToBodyguards.get(ownerId);
        if (owned == null || owned.isEmpty()) {
            return 0;
        }

        MinecraftServer server = level.getServer();
        boolean changed = false;
        Iterator<UUID> iterator = owned.iterator();
        while (iterator.hasNext()) {
            UUID entityId = iterator.next();
            Entity loaded = findLoadedEntity(server, entityId);
            if (loaded != null && (!loaded.isAlive() || loaded.isRemoved())) {
                iterator.remove();
                changed = true;
            }
        }

        if (owned.isEmpty()) {
            this.ownerToBodyguards.remove(ownerId);
            changed = true;
        }

        if (changed) {
            this.setDirty();
        }

        return owned.size();
    }

    private static Entity findLoadedEntity(MinecraftServer server, UUID entityId) {
        for (ServerLevel world : server.getAllLevels()) {
            Entity entity = world.getEntity(entityId);
            if (entity != null) {
                return entity;
            }
        }
        return null;
    }
}
