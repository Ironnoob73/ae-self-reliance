---
navigation:
  parent: _index.md
  title: Blasting Simulation Chamber
  icon: ae_crystal_industries:blasting_simulation_chamber
  position: 030
item_ids:
  - ae_crystal_industries:blasting_simulation_chamber
---

<Row gap="1">
    <BlockImage id="blasting_simulation_chamber" p:active="true" scale="8" />
</Row>

# Blasting Simulation Chamber

The **Blasting Simulation Chamber** is a block that used for processing *In-World Transformation* recipes.

For Explosion processing recipe (Like<ItemLink id="ae2:quantum_entangled_singularity" />), Place the raw materials along with <ItemLink id="minecraft:tnt" /> or <ItemLink id="ae2:tiny_tnt" /> into the input slot on the left, The Simulation Chamber will consume 100 AE and 1 processing charge (or explosives, if no charges remain) to process a recipe instantly, followed by a two-and-a-half-second cooldown (50 ticks) before the next operation.

One <ItemLink id="minecraft:tnt" /> fills 10 processing charges, while one <ItemLink id="ae2:tiny_tnt" /> fills 4 charges.

<Color id="red">**Note**</Color>: Any items not included in an Explosion processing recipe will be destroyed during the Explosion processing!

You can also insert a Fluid Ingredient Card to process items using "Submerge In" recipes. "Submerge In" recipes do not destroy the items, do not consume processing charges, and take precedence over Explosion recipes.

## Upgrade

- <ItemLink id="ae2:energy_card" /> Reduces cooldown by half a second (10 ticks), down to a minimum of half a second (10 ticks).

- Fluid Ingredient Card can process "Submerge In" recipe.

## Config

The processing charges that an item can fill are defined by the `ae_crystal_industries:blasting_fuel` data map, so data packs can add explosives items or change the amount of processing charges they provide.

## Recipe
<RecipeFor id="blasting_simulation_chamber" />