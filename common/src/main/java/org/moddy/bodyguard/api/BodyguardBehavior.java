package org.moddy.bodyguard.api;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardMode;

/**
 * Lifecycle and combat hook interface for custom {@link BodyguardType} variants.
 * <p>
 * Implement this interface and pass it to {@link BodyguardType.Builder#behavior(BodyguardBehavior)}
 * to attach custom logic to a bodyguard variant. Every method has a safe no-op default so you only
 * need to override the hooks your variant uses.
 */
public interface BodyguardBehavior {

    /**
     * Default no-op behavior used when a {@link BodyguardType} does not specify a custom behavior.
     */
    BodyguardBehavior NONE = new BodyguardBehavior() {};

    /**
     * Called once on the server when a bodyguard of this type is summoned from its structure.
     *
     * @param bodyguard the newly summoned bodyguard entity
     * @param level     the server level where it spawned
     * @param summoner  the player who placed the trigger block, or {@code null} if unknown
     */
    default void onSpawn(BodyguardEntity bodyguard, ServerLevel level, @Nullable Player summoner) {
    }

    /**
     * Called every server tick while the bodyguard is alive.
     * Useful for passive auras, periodic buffs, or custom timers.
     *
     * @param bodyguard the bodyguard entity
     * @param level     the current server level
     */
    default void onTick(BodyguardEntity bodyguard, ServerLevel level) {
    }

    /**
     * Called every client tick while the bodyguard is alive.
     * Useful for purely visual client-side particles or ambient effects.
     *
     * @param bodyguard the client-side bodyguard entity
     */
    default void onClientTick(BodyguardEntity bodyguard) {
    }

    /**
     * Called on the server right after the bodyguard lands a successful melee attack.
     * Useful for on-hit effects such as poison, wither, freezing, fire, or lifesteal.
     *
     * @param bodyguard the attacking bodyguard
     * @param target    the entity that was struck
     * @param level     the current server level
     */
    default void onAttack(BodyguardEntity bodyguard, LivingEntity target, ServerLevel level) {
    }

    /**
     * Called on the server right before the bodyguard takes damage.
     *
     * @param bodyguard the bodyguard taking damage
     * @param source    the incoming damage source
     * @param amount    the raw incoming damage amount
     * @param level     the current server level
     * @return {@code true} to allow the damage, or {@code false} to cancel it completely
     */
    default boolean onHurt(BodyguardEntity bodyguard, DamageSource source, float amount, ServerLevel level) {
        return true;
    }

    /**
     * Called on the server when the bodyguard dies, before vanilla death handling runs.
     * Useful for custom drops, death bursts, or special effects.
     *
     * @param bodyguard the dying bodyguard
     * @param source    the lethal damage source
     * @param level     the current server level
     */
    default void onDeath(BodyguardEntity bodyguard, DamageSource source, ServerLevel level) {
    }

    /**
     * Called on the server when the owner dismantles the bodyguard with Shears, right before it is discarded.
     *
     * @param bodyguard the bodyguard being dismantled
     * @param player    the owner dismantling it
     * @param level     the current server level
     */
    default void onDismantle(BodyguardEntity bodyguard, Player player, ServerLevel level) {
    }

    /**
     * Called when a player right-clicks the bodyguard (before built-in interactions such as repair, dismantle, or GUI).
     * Return {@link InteractionResult#PASS} to allow default interactions to proceed normally.
     *
     * @param bodyguard the bodyguard interacted with
     * @param player    the interacting player
     * @param hand      the hand used
     * @return an {@link InteractionResult}; return {@link InteractionResult#PASS} to continue default handling
     */
    default InteractionResult onInteract(BodyguardEntity bodyguard, Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    /**
     * Called on the server when the bodyguard is struck by lightning.
     *
     * @param bodyguard     the bodyguard struck by lightning
     * @param level         the current server level
     * @param lightningBolt the lightning entity
     * @return {@code true} if handled (cancels vanilla lightning damage/fire), or {@code false} for default behavior
     */
    default boolean onThunderHit(BodyguardEntity bodyguard, ServerLevel level, LightningBolt lightningBolt) {
        return false;
    }

    /**
     * Called on the server whenever the bodyguard switches behavior mode.
     *
     * @param bodyguard the bodyguard whose mode changed
     * @param oldMode   the previous mode
     * @param newMode   the newly selected mode
     */
    default void onModeChanged(BodyguardEntity bodyguard, BodyguardMode oldMode, BodyguardMode newMode) {
    }

    /**
     * Multiplier applied to the passive regeneration tick interval for this variant.
     * Values below {@code 1.0F} make passive regeneration faster (for example, {@code 0.67F} is ~50% faster).
     *
     * @param bodyguard the bodyguard regenerating
     * @return positive interval multiplier (default {@code 1.0F})
     */
    default float getRegenIntervalMultiplier(BodyguardEntity bodyguard) {
        return 1.0F;
    }
}
