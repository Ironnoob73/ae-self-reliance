---
navigation:
  parent: 0_index.md
  title: 爆破模拟仓
  icon: ae_crystal_industries:blasting_simulation_chamber
  position: 230
item_ids:
  - ae_crystal_industries:blasting_simulation_chamber
---

<Row gap="1">
    <BlockImage id="blasting_simulation_chamber" p:active="true" scale="8" />
</Row>

# 爆破模拟仓

**爆破模拟仓** 是用于处理 *世界交互* 配方的方块。

对于爆炸处理配方（如<ItemLink id="ae2:quantum_entangled_singularity" />），将原料与<ItemLink id="minecraft:tnt" />或<ItemLink id="ae2:tiny_tnt" />一同放置于左侧输入格内，模拟仓将消耗 20AE 瞬间完成配方处理，并冷却两秒半（50刻）再进行下一次处理。

**注意** ：任何不参与爆破配方的物品将会在配方处理时销毁！

## 升级

每张<ItemLink id="ae2:energy_card" />减少半秒（10刻）冷却，最多降低至半秒（10刻）。

插入流体原料卡可以处理浸入配方。