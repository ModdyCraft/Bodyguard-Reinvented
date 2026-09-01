# 🛡️ Mod Bodyguard - Bodyguard Cores

This mod introduces custom bodyguards to Minecraft Forge (1.21.1). Each bodyguard variant is defined by its core material, granting unique stats, visual identity, and defensive capabilities based on the block used to construct it.

---

## 💎 Core Variants & Stats (x1.68 Boosted)

Below is the list of core materials used to classify bodyguards within the mod system, along with their updated stats and descriptions:

| Core Type | Identifier (`core_id`) | Base Block | Health (HP) | Attack | Armor | Speed | Description / Combat Role |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Iron** | `iron_core` | Block of Iron | 67.0 (33.5♥) | 10.08 | 6.72 | 0.42 | **Balanced Tank:** Well-rounded stats for general protection and frontline combat. |
| **Copper** | `copper_core` | Block of Copper | 50.0 (25.0♥) | 6.72 | 3.36 | 0.47 | **Agile Scout:** Faster movement speed with moderate health for light encounters. |
| **Gold** | `gold_core` | Block of Gold | 40.0 (20.0♥) | 8.40 | 1.68 | 0.54 | **Light Speedster:** Highly mobile and reactive, compensating for lower armor. |
| **Diamond** | `diamond_core` | Block of Diamond | 101.0 (50.5♥) | 15.12 | 13.44 | 0.44 | **Heavy Bruiser:** High damage output and solid defense for dangerous fights. |
| **Emerald** | `emerald_core` | Block of Emerald | 59.0 (29.5♥) | 8.40 | 5.04 | 0.45 | **Utility Guard:** Moderate stats designed for support and specialized functions. |
| **Netherite** | `netherite_core` | Block of Netherite | 134.0 (67.0♥) | 20.16 | 20.16 | 0.42 | **Ultimate Fortress:** Maximum health, armor, and attack power; built to survive boss encounters. |

---

## 🏗️ Spawning Structure

Bodyguards are constructed in the world using a T-structure. Placing a **Carved Pumpkin** on top triggers the spawn:

```text
       [Carved Pumpkin]          <- Trigger Block (Placed last)
  [Wool] [Core Block] [Wool]     <- Arms & Core Block
            [Wool]               <- Base Block