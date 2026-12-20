package org.moddy.bodyguard.api;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Immutable definition of a Bodyguard variant, including its skin texture, core block(s),
 * repair item, combat stats, immunities, audio, particles, and custom {@link BodyguardBehavior}.
 * <p>
 * Create instances via {@link #builder(Identifier)} and register them in {@link BodyguardRegistry#register(BodyguardType)}.
 */
public final class BodyguardType {

    private final Identifier id;
    private final Identifier texture;
    private final String translationKey;
    private final double maxHealth;
    private final double attackDamage;
    private final double movementSpeed;
    private final double armor;
    private final double armorToughness;
    private final double knockbackResistance;
    private final boolean fireImmune;
    private final boolean fallDamageImmune;
    private final Supplier<Item> repairItem;
    private final Supplier<Block> coreBlock;
    private final List<Supplier<Block>> summonBlocks;
    private final SoundEvent hurtSound;
    private final SoundEvent deathSound;
    private final SoundEvent stepSound;
    private final SoundEvent repairSound;
    private final ParticleOptions summonParticle;
    private final BodyguardBehavior behavior;
    private final int legacyVariantId;

    private BodyguardType(Builder builder) {
        this.id = builder.id;
        this.texture = builder.texture;
        this.translationKey = builder.translationKey;
        this.maxHealth = builder.maxHealth;
        this.attackDamage = builder.attackDamage;
        this.movementSpeed = builder.movementSpeed;
        this.armor = builder.armor;
        this.armorToughness = builder.armorToughness;
        this.knockbackResistance = builder.knockbackResistance;
        this.fireImmune = builder.fireImmune;
        this.fallDamageImmune = builder.fallDamageImmune;
        this.repairItem = builder.repairItem;
        this.coreBlock = builder.coreBlock;
        List<Supplier<Block>> blocks = new ArrayList<>();
        blocks.add(builder.coreBlock);
        blocks.addAll(builder.extraSummonBlocks);
        this.summonBlocks = List.copyOf(blocks);
        this.hurtSound = builder.hurtSound;
        this.deathSound = builder.deathSound;
        this.stepSound = builder.stepSound;
        this.repairSound = builder.repairSound;
        this.summonParticle = builder.summonParticle;
        this.behavior = builder.behavior;
        this.legacyVariantId = builder.legacyVariantId;
    }

    /**
     * Starts building a new {@link BodyguardType} with the given unique registry ID.
     * <p>
     * By default:
     * <ul>
     *   <li>Texture defaults to {@code <namespace>:textures/entity/<path>_bodyguard.png}</li>
     *   <li>Translation key defaults to {@code entity.<namespace>.bodyguard.<path>}</li>
     * </ul>
     */
    public static Builder builder(@NotNull Identifier id) {
        return new Builder(id);
    }

    public Identifier getId() { return this.id; }
    public Identifier getTexture() { return this.texture; }
    public String getTranslationKey() { return this.translationKey; }
    public double getMaxHealth() { return this.maxHealth; }
    public double getAttackDamage() { return this.attackDamage; }
    public double getMovementSpeed() { return this.movementSpeed; }
    public double getArmor() { return this.armor; }
    public double getArmorToughness() { return this.armorToughness; }
    public double getKnockbackResistance() { return this.knockbackResistance; }
    public boolean isFireImmune() { return this.fireImmune; }
    public boolean isFallDamageImmune() { return this.fallDamageImmune; }
    public Item getRepairItem() { return this.repairItem.get(); }
    public Block getCoreBlock() { return this.coreBlock.get(); }
    public List<Supplier<Block>> getSummonBlockSuppliers() { return this.summonBlocks; }
    public SoundEvent getHurtSound() { return this.hurtSound; }
    public SoundEvent getDeathSound() { return this.deathSound; }
    public SoundEvent getStepSound() { return this.stepSound; }
    public SoundEvent getRepairSound() { return this.repairSound; }
    public ParticleOptions getSummonParticle() { return this.summonParticle; }
    public BodyguardBehavior getBehavior() { return this.behavior; }
    public int getLegacyVariantId() { return this.legacyVariantId; }

    @Override
    public String toString() {
        return "BodyguardType[" + this.id + "]";
    }

    public static final class Builder {
        private final Identifier id;
        private Identifier texture;
        private String translationKey;
        private double maxHealth = 60.0D;
        private double attackDamage = 8.0D;
        private double movementSpeed = 0.42D;
        private double armor = 4.0D;
        private double armorToughness = 0.0D;
        private double knockbackResistance = 0.25D;
        private boolean fireImmune = false;
        private boolean fallDamageImmune = false;
        private Supplier<Item> repairItem = () -> Items.IRON_INGOT;
        private Supplier<Block> coreBlock = () -> Blocks.IRON_BLOCK;
        private final List<Supplier<Block>> extraSummonBlocks = new ArrayList<>();
        private SoundEvent hurtSound = SoundEvents.IRON_GOLEM_HURT;
        private SoundEvent deathSound = SoundEvents.IRON_GOLEM_DEATH;
        private SoundEvent stepSound = SoundEvents.IRON_GOLEM_STEP;
        private SoundEvent repairSound = SoundEvents.IRON_GOLEM_REPAIR;
        private ParticleOptions summonParticle = ParticleTypes.HAPPY_VILLAGER;
        private BodyguardBehavior behavior = BodyguardBehavior.NONE;
        private int legacyVariantId = -1;

        private Builder(@NotNull Identifier id) {
            this.id = Objects.requireNonNull(id, "BodyguardType id cannot be null");
            this.texture = Identifier.fromNamespaceAndPath(
                    id.getNamespace(),
                    "textures/entity/" + id.getPath() + "_bodyguard.png"
            );
            this.translationKey = "entity." + id.getNamespace() + ".bodyguard." + id.getPath();
        }

        /**
         * Sets a custom 64x64 player-layout skin texture for this bodyguard type.
         */
        public Builder texture(@NotNull Identifier texture) {
            this.texture = Objects.requireNonNull(texture, "texture cannot be null");
            return this;
        }

        /**
         * Overrides the default display name translation key.
         */
        public Builder translationKey(@NotNull String translationKey) {
            this.translationKey = Objects.requireNonNull(translationKey, "translationKey cannot be null");
            return this;
        }

        /**
         * Sets the primary combat stats in one call.
         */
        public Builder stats(double maxHealth, double attackDamage, double movementSpeed, double armor) {
            this.maxHealth = maxHealth;
            this.attackDamage = attackDamage;
            this.movementSpeed = movementSpeed;
            this.armor = armor;
            return this;
        }

        public Builder maxHealth(double maxHealth) {
            this.maxHealth = maxHealth;
            return this;
        }

        public Builder attackDamage(double attackDamage) {
            this.attackDamage = attackDamage;
            return this;
        }

        public Builder movementSpeed(double movementSpeed) {
            this.movementSpeed = movementSpeed;
            return this;
        }

        public Builder armor(double armor) {
            this.armor = armor;
            return this;
        }

        public Builder toughness(double armorToughness) {
            this.armorToughness = armorToughness;
            return this;
        }

        public Builder knockbackResistance(double knockbackResistance) {
            this.knockbackResistance = knockbackResistance;
            return this;
        }

        public Builder fireImmune(boolean fireImmune) {
            this.fireImmune = fireImmune;
            return this;
        }

        public Builder fallDamageImmune(boolean fallDamageImmune) {
            this.fallDamageImmune = fallDamageImmune;
            return this;
        }

        /**
         * Sets the item used to manually repair this bodyguard via right-click.
         */
        public Builder repairItem(@NotNull Supplier<Item> repairItem) {
            this.repairItem = Objects.requireNonNull(repairItem, "repairItem cannot be null");
            return this;
        }

        /**
         * Sets the primary mineral/core block used in the T-structure to summon this bodyguard
         * and dropped back when dismantled with Shears.
         */
        public Builder coreBlock(@NotNull Supplier<Block> coreBlock) {
            this.coreBlock = Objects.requireNonNull(coreBlock, "coreBlock cannot be null");
            return this;
        }

        /**
         * Registers an additional block that can also be used as the center core to summon this variant.
         */
        public Builder additionalSummonBlock(@NotNull Supplier<Block> block) {
            this.extraSummonBlocks.add(Objects.requireNonNull(block, "block cannot be null"));
            return this;
        }

        /**
         * Registers multiple additional blocks that can summon this variant (for example, weathered/waxed variants).
         */
        public Builder additionalSummonBlocks(@NotNull Collection<Supplier<Block>> blocks) {
            this.extraSummonBlocks.addAll(Objects.requireNonNull(blocks, "blocks cannot be null"));
            return this;
        }

        /**
         * Sets the hurt, death, step, and repair sounds for this variant.
         */
        public Builder sounds(@NotNull SoundEvent hurt, @NotNull SoundEvent death, @NotNull SoundEvent step, @NotNull SoundEvent repair) {
            this.hurtSound = Objects.requireNonNull(hurt);
            this.deathSound = Objects.requireNonNull(death);
            this.stepSound = Objects.requireNonNull(step);
            this.repairSound = Objects.requireNonNull(repair);
            return this;
        }

        /**
         * Sets the particle burst displayed when this bodyguard is summoned.
         */
        public Builder summonParticle(@NotNull ParticleOptions particle) {
            this.summonParticle = Objects.requireNonNull(particle, "particle cannot be null");
            return this;
        }

        /**
         * Attaches custom lifecycle and combat hooks ({@code onTick}, {@code onDeath}, {@code onAttack}, etc.).
         */
        public Builder behavior(@NotNull BodyguardBehavior behavior) {
            this.behavior = Objects.requireNonNull(behavior, "behavior cannot be null");
            return this;
        }

        /**
         * Internal helper for mapping built-in variants to legacy integer NBT IDs.
         */
        public Builder legacyVariantId(int legacyVariantId) {
            this.legacyVariantId = legacyVariantId;
            return this;
        }

        public BodyguardType build() {
            return new BodyguardType(this);
        }
    }
}
