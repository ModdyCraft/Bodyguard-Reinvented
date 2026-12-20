package org.moddy.bodyguard.api;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moddy.bodyguard.BodyguardConstants;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardVariant;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Central public registry for all {@link BodyguardType} variants (both built-in and addon-provided).
 * <p>
 * Addon developers can register new bodyguard types (with custom skin textures, core blocks,
 * stats, and {@link BodyguardBehavior} hooks) during mod construction or {@code FMLCommonSetupEvent}:
 * <pre>{@code
 * BodyguardRegistry.register(
 *     BodyguardType.builder(Identifier.fromNamespaceAndPath("mymod", "amethyst"))
 *         .coreBlock(() -> Blocks.AMETHYST_BLOCK)
 *         .repairItem(() -> Items.AMETHYST_SHARD)
 *         .stats(80.0, 12.0, 0.46, 9.0)
 *         .behavior(new MyAmethystBehavior())
 *         .build()
 * );
 * }</pre>
 */
public final class BodyguardRegistry {

    private static final Map<Identifier, BodyguardType> TYPES = new ConcurrentHashMap<>();
    private static final Map<Integer, BodyguardType> LEGACY_BY_ID = new ConcurrentHashMap<>();
    private static volatile Map<Block, BodyguardType> blockLookupCache = null;

    public static final BodyguardType IRON;
    public static final BodyguardType COPPER;
    public static final BodyguardType GOLD;
    public static final BodyguardType DIAMOND;
    public static final BodyguardType EMERALD;
    public static final BodyguardType NETHERITE;

    static {
        IRON = register(BodyguardType.builder(id("iron"))
                .stats(67.0D, 10.08D, 0.42D, 6.72D)
                .toughness(1.0D)
                .knockbackResistance(0.40D)
                .repairItem(() -> Items.IRON_INGOT)
                .coreBlock(() -> Blocks.IRON_BLOCK)
                .sounds(SoundEvents.IRON_GOLEM_HURT, SoundEvents.IRON_GOLEM_DEATH, SoundEvents.IRON_GOLEM_STEP, SoundEvents.IRON_GOLEM_REPAIR)
                .legacyVariantId(0)
                .build());

        List<Supplier<Block>> extraCopperBlocks = new ArrayList<>();
        Blocks.COPPER_BLOCK.weathering().forEach(block -> extraCopperBlocks.add(() -> block));
        Blocks.COPPER_BLOCK.waxed().forEach(block -> extraCopperBlocks.add(() -> block));

        COPPER = register(BodyguardType.builder(id("copper"))
                .stats(50.0D, 6.72D, 0.47D, 3.36D)
                .toughness(0.0D)
                .knockbackResistance(0.20D)
                .repairItem(() -> Items.COPPER_INGOT)
                .coreBlock(() -> Blocks.COPPER_BLOCK.weathering().unaffected())
                .additionalSummonBlocks(extraCopperBlocks)
                .sounds(SoundEvents.COPPER_GOLEM_HURT, SoundEvents.COPPER_GOLEM_DEATH, SoundEvents.COPPER_GOLEM_STEP, SoundEvents.IRON_GOLEM_REPAIR)
                .behavior(new BodyguardBehavior() {
                    @Override
                    public boolean onThunderHit(BodyguardEntity bodyguard, ServerLevel level, LightningBolt lightningBolt) {
                        bodyguard.addEffect(new MobEffectInstance(MobEffects.SPEED, 300, 1));
                        bodyguard.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 300, 1));
                        level.sendParticles(
                                ParticleTypes.ELECTRIC_SPARK,
                                bodyguard.getX(),
                                bodyguard.getY() + 1.0D,
                                bodyguard.getZ(),
                                20,
                                0.5D,
                                0.7D,
                                0.5D,
                                0.15D
                        );
                        if (bodyguard.getOwner() instanceof Player ownerPlayer) {
                            ownerPlayer.sendOverlayMessage(Component.translatable("message.bodyguard.copper_supercharged", bodyguard.getDisplayName()));
                        }
                        return true;
                    }
                })
                .legacyVariantId(1)
                .build());

        GOLD = register(BodyguardType.builder(id("gold"))
                .stats(40.0D, 8.4D, 0.54D, 1.68D)
                .toughness(0.0D)
                .knockbackResistance(0.15D)
                .repairItem(() -> Items.GOLD_INGOT)
                .coreBlock(() -> Blocks.GOLD_BLOCK)
                .sounds(SoundEvents.IRON_GOLEM_HURT, SoundEvents.IRON_GOLEM_DEATH, SoundEvents.IRON_GOLEM_STEP, SoundEvents.IRON_GOLEM_REPAIR)
                .behavior(new BodyguardBehavior() {
                    @Override
                    public float getRegenIntervalMultiplier(BodyguardEntity bodyguard) {
                        return 0.67F;
                    }
                })
                .legacyVariantId(2)
                .build());

        DIAMOND = register(BodyguardType.builder(id("diamond"))
                .stats(101.0D, 15.12D, 0.44D, 13.44D)
                .toughness(4.0D)
                .knockbackResistance(0.60D)
                .fallDamageImmune(true)
                .repairItem(() -> Items.DIAMOND)
                .coreBlock(() -> Blocks.DIAMOND_BLOCK)
                .sounds(SoundEvents.AMETHYST_BLOCK_CHIME, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundEvents.AMETHYST_BLOCK_CHIME, SoundEvents.AMETHYST_BLOCK_RESONATE)
                .legacyVariantId(3)
                .build());

        EMERALD = register(BodyguardType.builder(id("emerald"))
                .stats(59.0D, 8.4D, 0.45D, 5.04D)
                .toughness(1.0D)
                .knockbackResistance(0.25D)
                .fallDamageImmune(true)
                .repairItem(() -> Items.EMERALD)
                .coreBlock(() -> Blocks.EMERALD_BLOCK)
                .sounds(SoundEvents.AMETHYST_BLOCK_CHIME, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundEvents.AMETHYST_BLOCK_CHIME, SoundEvents.AMETHYST_BLOCK_RESONATE)
                .behavior(new BodyguardBehavior() {
                    @Override
                    public void onTick(BodyguardEntity bodyguard, ServerLevel level) {
                        if (bodyguard.tickCount % 100 != 0) {
                            return;
                        }
                        LivingEntity owner = bodyguard.getOwner();
                        if (owner != null && owner.isAlive()
                                && owner.level() == level
                                && owner.getHealth() < owner.getMaxHealth()
                                && bodyguard.distanceToSqr(owner) <= 100.0D) {
                            owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, true));
                            level.sendParticles(
                                    ParticleTypes.HAPPY_VILLAGER,
                                    owner.getX(),
                                    owner.getY() + 1.0D,
                                    owner.getZ(),
                                    5,
                                    0.35D,
                                    0.4D,
                                    0.35D,
                                    0.02D
                            );
                        }
                    }
                })
                .legacyVariantId(4)
                .build());

        NETHERITE = register(BodyguardType.builder(id("netherite"))
                .stats(134.0D, 20.16D, 0.42D, 20.16D)
                .toughness(8.0D)
                .knockbackResistance(1.00D)
                .fireImmune(true)
                .fallDamageImmune(true)
                .repairItem(() -> Items.NETHERITE_INGOT)
                .coreBlock(() -> Blocks.NETHERITE_BLOCK)
                .sounds(SoundEvents.IRON_GOLEM_HURT, SoundEvents.ANVIL_DESTROY, SoundEvents.IRON_GOLEM_STEP, SoundEvents.ANVIL_USE)
                .summonParticle(ParticleTypes.FLAME)
                .legacyVariantId(5)
                .build());
    }

    private BodyguardRegistry() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(BodyguardConstants.MODID, path);
    }

    /**
     * Registers a new {@link BodyguardType}. Duplicate IDs throw an {@link IllegalArgumentException}.
     * Safe to call during mod construction or {@code FMLCommonSetupEvent}.
     */
    public static BodyguardType register(@NotNull BodyguardType type) {
        Objects.requireNonNull(type, "BodyguardType cannot be null");
        BodyguardType previous = TYPES.putIfAbsent(type.getId(), type);
        if (previous != null) {
            throw new IllegalArgumentException("Duplicate BodyguardType id: " + type.getId());
        }
        if (type.getLegacyVariantId() >= 0) {
            LEGACY_BY_ID.put(type.getLegacyVariantId(), type);
        }
        blockLookupCache = null; // Invalidate lazy block cache
        return type;
    }

    /**
     * Returns the {@link BodyguardType} registered under {@code id}, or {@code null} if not registered.
     */
    public static @Nullable BodyguardType get(@Nullable Identifier id) {
        return id != null ? TYPES.get(id) : null;
    }

    /**
     * Returns the {@link BodyguardType} for {@code id}, falling back to {@link #IRON} if missing.
     */
    public static @NotNull BodyguardType getOrDefault(@Nullable Identifier id) {
        BodyguardType found = get(id);
        return found != null ? found : IRON;
    }

    /**
     * Parses a string identifier (e.g. {@code "mymod:amethyst"}) and resolves its {@link BodyguardType},
     * falling back to {@link #IRON} if invalid or unregistered.
     */
    public static @NotNull BodyguardType parseOrDefault(@Nullable String idString) {
        if (idString == null || idString.isEmpty()) {
            return IRON;
        }
        Identifier parsed = Identifier.tryParse(idString);
        return getOrDefault(parsed);
    }

    /**
     * Resolves a legacy integer variant ID (0–5) from older world saves.
     */
    public static @NotNull BodyguardType byLegacyId(int legacyId) {
        return LEGACY_BY_ID.getOrDefault(legacyId, IRON);
    }

    /**
     * Converts a built-in {@link BodyguardVariant} enum value into its {@link BodyguardType}.
     */
    public static @NotNull BodyguardType fromVariant(@NotNull BodyguardVariant variant) {
        return byLegacyId(variant.getId());
    }

    /**
     * Finds the {@link BodyguardType} whose summon core block matches {@code block}, or {@code null} if none matches.
     */
    public static @Nullable BodyguardType getByCoreBlock(@NotNull Block block) {
        Map<Block, BodyguardType> cache = blockLookupCache;
        if (cache == null) {
            cache = rebuildBlockCache();
            blockLookupCache = cache;
        }
        return cache.get(block);
    }

    private static Map<Block, BodyguardType> rebuildBlockCache() {
        Map<Block, BodyguardType> map = new LinkedHashMap<>();
        for (BodyguardType type : TYPES.values()) {
            for (Supplier<Block> supplier : type.getSummonBlockSuppliers()) {
                Block block = supplier.get();
                if (block != null) {
                    map.putIfAbsent(block, type);
                }
            }
        }
        return Collections.unmodifiableMap(map);
    }

    /**
     * Checks whether a {@link BodyguardType} with the given ID is registered.
     */
    public static boolean isRegistered(@NotNull Identifier id) {
        return TYPES.containsKey(id);
    }

    /**
     * Returns an unmodifiable view of all registered bodyguard types (built-in and addon-provided).
     */
    public static Collection<BodyguardType> getAll() {
        return Collections.unmodifiableCollection(TYPES.values());
    }
}
