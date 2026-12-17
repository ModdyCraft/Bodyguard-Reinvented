package org.moddy.bodyguard.entity.ai;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.moddy.bodyguard.entity.BodyguardEntity;

import java.util.EnumSet;

/**
 * Mantiene quieto al guardaespaldas y mirando al jugador mientras su GUI esté abierta,
 * sin modificar el modo seleccionado (Follow/Patrol/Stay/Passive). Al cerrar la GUI,
 * retoma inmediatamente el comportamiento configurado.
 */
public class BodyguardHoldStillForGuiGoal extends Goal {

    private final BodyguardEntity bodyguard;

    public BodyguardHoldStillForGuiGoal(BodyguardEntity bodyguard) {
        this.bodyguard = bodyguard;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.bodyguard.isGuiOpen();
    }

    @Override
    public boolean canContinueToUse() {
        return this.bodyguard.isGuiOpen();
    }

    @Override
    public void start() {
        this.bodyguard.getNavigation().stop();
        this.bodyguard.setJumping(false);
    }

    @Override
    public void tick() {
        this.bodyguard.getNavigation().stop();
        this.bodyguard.setJumping(false);

        Player viewer = this.bodyguard.getGuiViewer();
        if (viewer != null && viewer.isAlive()) {
            this.bodyguard.getLookControl().setLookAt(viewer, 30.0F, 30.0F);
        }
    }
}
