package org.moddy.bodyguard.entity.ai;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.moddy.bodyguard.config.BodyguardConfig;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardMode;

import java.util.EnumSet;
import java.util.List;

/**
 * Permite al guardaespaldas levantar el escudo dinámicamente para bloquear:
 * - Proyectiles entrantes (flechas, bolas de fuego, virotes, tridentes, etc.).
 * - Enemigos a distancia mientras acorta distancia o mantiene posición.
 * - Golpes cuerpo a cuerpo en ventanas tácticas de bloqueo y contraataque.
 * - Amenazas cercanas mientras está en modo Quedarse (STAY) o Pasivo (PASSIVE).
 */
public class BodyguardShieldGoal extends Goal {

    private static final double PROJECTILE_DETECT_RADIUS = 12.0D;
    private static final double RANGED_DETECT_RADIUS = 16.0D;
    private static final double RANGED_MIN_BLOCK_DIST_SQR = 3.2D * 3.2D;
    private static final double DEFENSIVE_MELEE_RADIUS = 6.0D;

    private final BodyguardEntity bodyguard;
    private @Nullable Entity currentThreat;
    private int projectileHoldTicks = 0;

    public BodyguardShieldGoal(BodyguardEntity bodyguard) {
        this.bodyguard = bodyguard;
        // Sin flags de MOVE/LOOK para poder avanzar bloqueando flechas junto con MeleeAttackGoal
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Override
    public boolean canUse() {
        if (!BodyguardConfig.SHIELD_BLOCKING_ENABLED.get() || !this.bodyguard.canUseShield()) {
            return false;
        }
        this.currentThreat = findThreatToBlock();
        return this.currentThreat != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (!BodyguardConfig.SHIELD_BLOCKING_ENABLED.get() || !this.bodyguard.canUseShield()) {
            return false;
        }
        this.currentThreat = findThreatToBlock();
        return this.currentThreat != null || this.projectileHoldTicks > 0;
    }

    @Override
    public void start() {
        raiseShield();
    }

    @Override
    public void stop() {
        this.currentThreat = null;
        this.projectileHoldTicks = 0;
        if (this.bodyguard.isUsingShield()) {
            this.bodyguard.stopUsingItem();
        }
    }

    @Override
    public void tick() {
        if (this.projectileHoldTicks > 0) {
            this.projectileHoldTicks--;
        }

        if (!this.bodyguard.canUseShield()) {
            if (this.bodyguard.isUsingShield()) {
                this.bodyguard.stopUsingItem();
            }
            return;
        }

        raiseShield();

        if (this.currentThreat != null && this.currentThreat.isAlive()) {
            faceEntity(this.currentThreat);
        }
    }

    private void raiseShield() {
        InteractionHand shieldHand = this.bodyguard.getShieldHand();
        if (shieldHand != null && !this.bodyguard.isUsingShield()) {
            this.bodyguard.startUsingItem(shieldHand);
        }
    }

    private void faceEntity(Entity threat) {
        this.bodyguard.getLookControl().setLookAt(threat, 45.0F, 45.0F);
        double dx = threat.getX() - this.bodyguard.getX();
        double dz = threat.getZ() - this.bodyguard.getZ();
        if (dx * dx + dz * dz > 1.0E-4D) {
            float targetYaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            this.bodyguard.setYHeadRot(targetYaw);
            this.bodyguard.setYRot(targetYaw);
        }
    }

    private @Nullable Entity findThreatToBlock() {
        // 1. Prioridad máxima: proyectiles volando hacia el guardaespaldas
        Projectile incomingProjectile = findIncomingProjectile();
        if (incomingProjectile != null) {
            this.projectileHoldTicks = 10;
            return incomingProjectile;
        }

        // 2. Objetivo actual de combate
        LivingEntity target = this.bodyguard.getTarget();
        if (target != null && target.isAlive()) {
            double distSqr = this.bodyguard.distanceToSqr(target);

            // Si el enemigo es a distancia y todavía estamos lejos, bloquear mientras nos acercamos
            if (isRangedAttacker(target) && distSqr > RANGED_MIN_BLOCK_DIST_SQR && this.bodyguard.getSensing().hasLineOfSight(target)) {
                return target;
            }

            // Si estamos en ventana táctica de guardia cuerpo a cuerpo
            if (this.bodyguard.shouldHoldShieldInMelee() && distSqr <= 25.0D) {
                return target;
            }
        }

        // 3. Enemigos a distancia cercanos que nos estén apuntando (incluso sin ser nuestro target actual)
        LivingEntity nearbyRanged = findNearbyRangedThreat();
        if (nearbyRanged != null) {
            return nearbyRanged;
        }

        // 4. En modo Quedarse (STAY), Pasivo (PASSIVE) o durante guardia activa tras recibir daño:
        //    levantar el escudo frente a hostiles muy cercanos para autodefensa
        boolean defensiveStance = this.bodyguard.getMode() == BodyguardMode.STAY
                || this.bodyguard.getMode() == BodyguardMode.PASSIVE
                || this.bodyguard.shouldHoldShieldInMelee();

        if (defensiveStance) {
            LivingEntity nearbyHostile = findNearestCloseHostile();
            if (nearbyHostile != null) {
                return nearbyHostile;
            }
        }

        return null;
    }

    private @Nullable Projectile findIncomingProjectile() {
        AABB searchBox = this.bodyguard.getBoundingBox().inflate(PROJECTILE_DETECT_RADIUS);
        List<Projectile> projectiles = this.bodyguard.level().getEntitiesOfClass(
                Projectile.class,
                searchBox,
                proj -> proj.isAlive() && !proj.onGround() && proj.getOwner() != this.bodyguard
        );

        Vec3 bodyguardCenter = this.bodyguard.getBoundingBox().getCenter();
        Projectile closest = null;
        double closestDistSqr = Double.MAX_VALUE;

        for (Projectile projectile : projectiles) {
            Vec3 velocity = projectile.getDeltaMovement();
            double speedSqr = velocity.lengthSqr();
            if (speedSqr < 0.04D) {
                continue;
            }

            Vec3 toBodyguard = bodyguardCenter.subtract(projectile.position());
            double distSqr = toBodyguard.lengthSqr();
            if (distSqr < 0.01D) {
                continue;
            }

            // Comprobar que el proyectil se dirige hacia el guardaespaldas
            double dot = toBodyguard.normalize().dot(velocity.normalize());
            if (dot > 0.78D && distSqr < closestDistSqr) {
                closestDistSqr = distSqr;
                closest = projectile;
            }
        }

        return closest;
    }

    private @Nullable LivingEntity findNearbyRangedThreat() {
        AABB searchBox = this.bodyguard.getBoundingBox().inflate(RANGED_DETECT_RADIUS);
        List<LivingEntity> threats = this.bodyguard.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity.isAlive()
                        && entity instanceof Enemy
                        && isRangedAttacker(entity)
                        && this.bodyguard.distanceToSqr(entity) > RANGED_MIN_BLOCK_DIST_SQR
                        && this.bodyguard.getSensing().hasLineOfSight(entity)
        );

        LivingEntity closest = null;
        double closestDistSqr = Double.MAX_VALUE;
        for (LivingEntity threat : threats) {
            // Priorizar mobs que están cargando un disparo o nos están mirando
            if (threat.isUsingItem() || threat.getLastHurtByMob() == this.bodyguard || this.bodyguard.getTarget() == threat) {
                double distSqr = this.bodyguard.distanceToSqr(threat);
                if (distSqr < closestDistSqr) {
                    closestDistSqr = distSqr;
                    closest = threat;
                }
            }
        }
        return closest;
    }

    private @Nullable LivingEntity findNearestCloseHostile() {
        AABB searchBox = this.bodyguard.getBoundingBox().inflate(DEFENSIVE_MELEE_RADIUS);
        List<LivingEntity> hostiles = this.bodyguard.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity.isAlive()
                        && entity instanceof Enemy
                        && this.bodyguard.getSensing().hasLineOfSight(entity)
        );

        LivingEntity closest = null;
        double closestDistSqr = Double.MAX_VALUE;
        for (LivingEntity hostile : hostiles) {
            double distSqr = this.bodyguard.distanceToSqr(hostile);
            if (distSqr < closestDistSqr) {
                closestDistSqr = distSqr;
                closest = hostile;
            }
        }
        return closest;
    }

    private static boolean isRangedAttacker(LivingEntity entity) {
        return entity instanceof RangedAttackMob || entity instanceof CrossbowAttackMob;
    }
}
