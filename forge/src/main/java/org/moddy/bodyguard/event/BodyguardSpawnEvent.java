package org.moddy.bodyguard.event;

import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.moddy.bodyguard.Bodyguard;

@Mod.EventBusSubscriber(modid = Bodyguard.MODID)
public class BodyguardSpawnEvent {

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        BodyguardSummonHandler.trySummon(
                event.getLevel(),
                event.getPos(),
                event.getPlacedBlock(),
                event.getEntity()
        );
    }
}
