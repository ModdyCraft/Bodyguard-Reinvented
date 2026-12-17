<div align="center">

![Bodyguard Reinvented Banner](docs/images/banner.jpg)

# 🛡️ Bodyguard Reinvented

**Summon, equip, and command loyal mineral-core bodyguards with tactical combat AI, shield blocking, ranged weapons, unique passives, and a dedicated management GUI.**

[![Minecraft](https://img.shields.io/badge/Minecraft-26.4-62B47A?style=for-the-badge&logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Forge](https://img.shields.io/badge/Forge-67.0.5+-1E3A5F?style=for-the-badge)](https://files.minecraftforge.net/)
[![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)

</div>

---

## ✨ Overview

**Bodyguard Reinvented** brings smart, customizable, player-built bodyguards to Minecraft Forge **26.4**. Build a simple wool-and-mineral T-structure topped with a Carved Pumpkin to summon your own loyal protector—each mineral core grants distinct stats, immunities, material sounds, and a **unique signature passive**.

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

## 🏆 Advancements & Languages

- **Advancements:** Includes *Personal Security* (summon your first Bodyguard) and *Unstoppable Protector* (summon a Netherite Bodyguard) under the **Adventure** tab.
- **Built-in Languages:** English (`en_us`), Spanish (`es_es`), and Peruvian Spanish (`es_pe`).

---

## 📦 Installation

1. Install **Minecraft 26.4** with **Minecraft Forge `67.0.5` or newer** (requires **Java 25**).
2. Download the latest `bodyguard-1.0.3.jar` release.
3. Place the `.jar` file inside your `.minecraft/mods` folder (and server `mods` folder for multiplayer).
4. Launch the game and build your first Bodyguard!

---

<div align="center">
Made with ❤️ by <b>Moddy</b> • Licensed under the <a href="LICENSE">MIT License</a>
</div>
