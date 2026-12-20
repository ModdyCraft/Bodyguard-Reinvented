<div align="center">

![Bodyguard Reinvented Banner](docs/images/banner.jpg)

# 🛡️ Bodyguard Reinvented

**Summon, equip, and command loyal mineral-core bodyguards with tactical combat AI, shield blocking, ranged weapons, unique passives, and a dedicated management GUI.**

[![Minecraft](https://img.shields.io/badge/Minecraft-26.4-62B47A?style=for-the-badge&logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Forge](https://img.shields.io/badge/Forge-67.0.5+-1E3A5F?style=for-the-badge)](https://files.minecraftforge.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-26.4.0+-D97706?style=for-the-badge)](https://neoforged.net/)
[![Fabric](https://img.shields.io/badge/Fabric-0.20.1+-DBD0B4?style=for-the-badge)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)

</div>

---

## ✨ Overview

**Bodyguard Reinvented** brings smart, customizable, player-built bodyguards to Minecraft **26.4** (**Forge**, **NeoForge**, and **Fabric**). Build a simple wool-and-mineral T-structure topped with a Carved Pumpkin to summon your own loyal protector—each mineral core grants distinct stats, immunities, material sounds, and a **unique signature passive**.

Outfit your squad through a clean **Equipment & Command GUI** with full armor sets, swords, axes, spears, maces, tridents, bows, crossbows, shields, and Totems of Undying, then assign each guard to **Follow**, **Patrol**, **Sit / Stay**, or go **Passive**.

---

## 🏗️ How to Summon

Build a classic T-shape out of any **Wool** with your chosen **Mineral Core Block** in the center, then place a **Carved Pumpkin** on top as the final block:

![Summoning Structure](docs/images/summoning_structure.jpg)

```text
       [Carved Pumpkin]          <- Trigger Block (placed last)
  [Wool] [Core Block] [Wool]     <- Arms (any Wool) & Mineral Core
            [Wool]               <- Base Block (any Wool)
```

> **Tip:** All Copper Block oxidation and waxed states work for summoning a **Copper Bodyguard**. In Creative mode, you can also use the **Bodyguard Spawn Egg** (right-click an unclaimed bodyguard with an empty hand to recruit it).

---

## 💎 Mineral Core Variants & Unique Passives

Every core material creates a distinct combat archetype with its own repair material, material-themed sound effects, and passive ability:

| Variant | Core Block | Repair Item | Health | Attack | Armor | Toughness | KB Res. | Speed | Immunities & Unique Passive |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| **Iron** | Block of Iron | Iron Ingot | 67.0 *(33.5♥)* | 10.08 | 6.72 | 1.0 | 40% | 0.42 | **Balanced Tank:** Sturdy all-around frontline defender. |
| **Copper** | Any Copper Block | Copper Ingot | 50.0 *(25.0♥)* | 6.72 | 3.36 | 0.0 | 20% | 0.47 | **Lightning Conductor:** Immune to lightning; struck by lightning grants **Speed II + Strength II** for 15s with electric sparks. |
| **Gold** | Block of Gold | Gold Ingot | 40.0 *(20.0♥)* | 8.40 | 1.68 | 0.0 | 15% | 0.54 | **Swift Recovery:** Fastest movement speed + **50% faster passive regeneration**. |
| **Diamond** | Block of Diamond | Diamond | 101.0 *(50.5♥)* | 15.12 | 13.44 | 4.0 | 60% | 0.44 | **Heavy Vanguard:** Fall-damage immune with high armor toughness and knockback resistance. |
| **Emerald** | Block of Emerald | Emerald | 59.0 *(29.5♥)* | 8.40 | 5.04 | 1.0 | 25% | 0.45 | **Guardian Aura:** Fall-damage immune; periodically grants **Regeneration I** to its injured owner within 10 blocks. |
| **Netherite** | Block of Netherite | Netherite Ingot | 134.0 *(67.0♥)* | 20.16 | 20.16 | 8.0 | 100% | 0.42 | **Unstoppable Juggernaut:** Immune to **fire, lava, fall damage, and knockback**. |

---

## ⚔️ Tactical Combat AI & Features

![Tactical Combat & Features Showcase](docs/images/combat_showcase.jpg)

### 🛡️ Active Shield Defense
Equip a **Shield** in the offhand slot and your bodyguard fights like a trained knight:
- **Reactive Projectile Blocking:** Detects incoming arrows, crossbow bolts, fireballs, and tridents and immediately turns and raises its shield.
- **Advancing Under Fire:** Marches forward with its shield raised against Skeletons, Pillagers, and Blazes, then drops guard to strike at close range.
- **Melee Block & Counter-Attack:** Weaves tactical shield blocks between melee swings (blocking more often below 45% HP) and opens fast counter-attack windows right after a successful block.
- **Vanilla-Accurate Mechanics:** Blocking slows walking speed realistically, wears shield durability, plays shield block sounds, and respects **axe shield-disable cooldowns** (e.g., Vindicators and Piglin Brutes).

### 🏹 Ranged & Multi-Weapon Mastery
- **Bows & Crossbows:** Bodyguards equipped with a bow or crossbow hold range, aim with native animations, inherit enchantments (*Power, Flame, Punch, Multishot, Piercing*), and **tactically kite backward** when melee enemies get too close.
- **Tridents:** Automatically hurl tridents at mid-to-long-range threats (6–18 blocks) without losing the equipped trident, and switch seamlessly to melee when enemies close in.
- **Full Melee Arsenal:** Supports Swords, Axes, **Spears**, Maces, and tools, plus **Totems of Undying** in the offhand (with an instant alert to the owner when a totem saves a bodyguard).
- **Smart Loot Pickup:** Picks up upgraded weapons, armor, shields, or totems from the ground while evaluating attack damage, armor, toughness, and enchantments.

### 🧭 4 Behavior Modes & Dedicated Sitting Pose
| Mode | Behavior |
| :--- | :--- |
| **Follow** | Follows the owner, defends against attackers, engages targets the owner hits, and clears nearby visible hostiles. |
| **Patrol** | Marks the current block as a **Guard Post**, patrols the surrounding area, engages threats nearby, and returns home after combat—never teleporting away from your base. |
| **Sit / Stay** | Sits neatly on the ground with a dedicated **seated model pose & lowered hitbox/nametag** while still defending itself with shields or ranged weapons if threatened. |
| **Passive** | Follows the owner peacefully without attacking, while still raising its shield if attacked. |

### 🔒 Built-in Safety & Quality of Life
- **Creeper-Safe by Default:** Bodyguards avoid provoking Creepers unless enabled in config.
- **Friendly-Fire Protection:** Owners cannot accidentally hurt their own bodyguards, and allied guards will not hurt each other.
- **Zero Gear Loss:** Equipped weapons, armor, shields, and totems are always dropped on death (configurable) and when dismantling with Shears.
- **Global Per-Player Limit:** Enforced across unloaded chunks and all dimensions via persistent server `SavedData` (default: 3 active bodyguards per player).
- **Low-Health Warning & Auto-Regen:** Emits subtle smoke particles below 30% HP and passively regenerates with heart particles when injured.

---

## 🖥️ Management GUI & Controls

| Action | Result |
| :--- | :--- |
| **Shift + Right-Click** *(owner)* | Opens the **Bodyguard Management GUI** (live 3D rotating preview, 4 armor slots, mainhand & offhand slots with Shift-click support, live HP/ATK/ARM bar, and 4 quick Mode buttons). The bodyguard politely **stays still and looks at you** while the GUI is open, then resumes its chosen mode when closed. |
| **Right-Click** *(empty hand)* | Quickly cycles modes (`Follow → Patrol → Sit / Stay → Passive`), or claims an untamed bodyguard. |
| **Right-Click with Repair Material** | Manually repairs **25% max HP** using the variant's ingot/gem with heart particles and repair audio. |
| **Right-Click with Shears** | Safely dismantles the bodyguard, returning its **Mineral Core Block** and all equipped gear. |

---

## ⚙️ Configuration

Edit `config/bodyguard_reinvented-common.toml` to tune the mod for singleplayer or multiplayer servers:

| Option | Default | Description |
| :--- | :---: | :--- |
| `maxBodyguardsPerPlayer` | `3` | Maximum active bodyguards per player across all dimensions (`1–50`). |
| `dropEquipmentOnDeath` | `true` | Always drop all equipped weapons, shields, and armor when a bodyguard dies. |
| `preventFriendlyFire` | `true` | Prevent owners and allied bodyguards from damaging each other. |
| `attackCreepers` | `false` | Allow bodyguards to proactively target Creepers. |
| `shieldBlockingEnabled` | `true` | Enable active shield-blocking AI. |
| `regenEnabled` | `true` | Enable passive health regeneration. |
| `regenIntervalTicks` | `200` | Ticks between passive healing cycles (`20` ticks = 1 second). |
| `regenHealthThreshold` | `0.88` | Health ratio below which passive healing triggers. |
| `regenHealPercentage` | `0.10` | Fraction of max HP restored per passive heal tick. |
| `manualHealPercentage` | `0.25` | Fraction of max HP restored per repair item used. |

---

## 🧩 Developer & Addon API

**Bodyguard Reinvented** can be used as a library dependency so other mods can add **custom bodyguard variants, custom 64×64 skins, custom core blocks, and full lifecycle/combat behaviors** with minimal boilerplate.

### 1. Add as a Dependency

#### Option A — Modrinth Maven (`build.gradle`)
```groovy
repositories {
    maven { url = 'https://api.modrinth.com/maven' }
}

dependencies {
    implementation 'maven.modrinth:bodyguard-reinvented:1.0.5'
}
```

#### Option B — Local Maven (`./gradlew publishToMavenLocal`)
Publish this project locally (`./gradlew publishToMavenLocal`), then add to your addon's `build.gradle`:
```groovy
repositories {
    mavenLocal()
}

dependencies {
    implementation 'org.moddy.bodyguard:bodyguard-reinvented:1.0.5'
}
```

And declare the dependency in your addon's `META-INF/mods.toml`:
```toml
[[dependencies.your_modid]]
modId="bodyguard_reinvented"
mandatory=true
versionRange="[1.0.5,)"
ordering="AFTER"
side="BOTH"
```

### 2. Register a Custom Bodyguard & Skin

Call `BodyguardRegistry.register(...)` during your mod constructor or `FMLCommonSetupEvent`:

```java
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.moddy.bodyguard.api.BodyguardBehavior;
import org.moddy.bodyguard.api.BodyguardRegistry;
import org.moddy.bodyguard.api.BodyguardType;
import org.moddy.bodyguard.entity.BodyguardEntity;

public class MyAddonBodyguards {

    public static void register() {
        BodyguardRegistry.register(
            BodyguardType.builder(Identifier.fromNamespaceAndPath("mymod", "amethyst"))
                // Optional: defaults to mymod:textures/entity/amethyst_bodyguard.png (standard 64x64 skin layout)
                .texture(Identifier.fromNamespaceAndPath("mymod", "textures/entity/amethyst_bodyguard.png"))
                .coreBlock(() -> Blocks.AMETHYST_BLOCK)
                .repairItem(() -> Items.AMETHYST_SHARD)
                .stats(80.0D, 12.0D, 0.46D, 9.0D) // maxHealth, attackDamage, movementSpeed, armor
                .toughness(2.0D)
                .knockbackResistance(0.5D)
                .fallDamageImmune(true)
                .behavior(new BodyguardBehavior() {
                    @Override
                    public void onTick(BodyguardEntity bodyguard, ServerLevel level) {
                        // Runs every server tick while alive
                    }

                    @Override
                    public void onAttack(BodyguardEntity bodyguard, LivingEntity target, ServerLevel level) {
                        // Apply Glowing for 5s on every melee hit
                        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                    }

                    @Override
                    public void onDeath(BodyguardEntity bodyguard, DamageSource source, ServerLevel level) {
                        // Runs on the server when the bodyguard dies
                    }
                })
                .build()
        );
    }
}
```

Then place your **64×64 player-format skin** at:
```text
src/main/resources/assets/mymod/textures/entity/amethyst_bodyguard.png
```
And add the localized name to your `lang/en_us.json`:
```json
{
  "entity.mymod.bodyguard.amethyst": "Amethyst Bodyguard"
}
```
That's it—no custom entity, renderer, or spawn event code needed! Players can immediately summon your variant using the T-structure with your core block, equip it in the GUI, and repair or dismantle it.

### 3. Available `BodyguardBehavior` Hooks

Override only the hooks you need—every method has a safe default implementation:

| Hook | Runs On | Purpose |
| :--- | :---: | :--- |
| `onSpawn(bodyguard, level, summoner)` | Server | Runs once when summoned from a T-structure. |
| `onTick(bodyguard, level)` | Server | Runs every server tick while alive (auras, timers, buffs). |
| `onClientTick(bodyguard)` | Client | Runs every client tick while alive (ambient client particles). |
| `onAttack(bodyguard, target, level)` | Server | Runs after landing a melee attack (on-hit debuffs, lifesteal, etc.). |
| `onHurt(bodyguard, source, amount, level)` | Server | Runs before taking damage; return `false` to cancel the damage. |
| `onDeath(bodyguard, source, level)` | Server | Runs on death before drops/vanilla handling (custom loot or effects). |
| `onDismantle(bodyguard, player, level)` | Server | Runs when dismantled with Shears right before discarding. |
| `onInteract(bodyguard, player, hand)` | Both | Custom right-click handler; return `InteractionResult.PASS` to continue default actions. |
| `onThunderHit(bodyguard, level, lightning)` | Server | Runs when struck by lightning; return `true` to cancel vanilla lightning damage. |
| `onModeChanged(bodyguard, oldMode, newMode)` | Server | Runs whenever the bodyguard switches behavior mode. |
| `getRegenIntervalMultiplier(bodyguard)` | Server | Scales passive regeneration interval (`< 1.0F` = faster regen). |

---

## 🏆 Advancements & Languages

- **Advancements:** Includes *Personal Security* (summon your first Bodyguard) and *Unstoppable Protector* (summon a Netherite Bodyguard) under the **Adventure** tab.
- **Built-in Languages:** English (`en_us`), Spanish (`es_es`), and Peruvian Spanish (`es_pe`).

---

## 📦 Installation

1. Install **Minecraft 26.4** (requires **Java 25**) with your preferred mod loader:
   - **Minecraft Forge** `67.0.5+`
   - **NeoForge** `26.4.0+`
   - **Fabric Loader** `0.20.1+` + **Fabric API** (`0.169.4+26.4` or newer)
2. Download the matching `.jar` for your loader:
   - `bodyguard-reinvented-forge-26.4-1.0.5.jar`
   - `bodyguard-reinvented-neoforge-26.4-1.0.5.jar`
   - `bodyguard-reinvented-fabric-26.4-1.0.5.jar`
3. Place the `.jar` file inside your `.minecraft/mods` folder (and server `mods` folder for multiplayer).
4. Launch the game and build your first Bodyguard!

## 🛠️ Building & Exporting All Loaders

This workspace uses a multi-loader Gradle setup (`common`, `forge`, `neoforge`, `fabric`):

```bash
# Build and export ready-to-play JARs for Forge, NeoForge, and Fabric into build/export/
./gradlew exportAll

# Or build a specific loader only:
./gradlew :forge:jar
./gradlew :neoforge:jar
./gradlew :fabric:jar
```

---

<div align="center">
Made with ❤️ by <b>Moddy</b> • Licensed under the <a href="LICENSE">MIT License</a>
</div>
