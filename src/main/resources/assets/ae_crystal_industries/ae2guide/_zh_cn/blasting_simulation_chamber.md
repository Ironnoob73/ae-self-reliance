---
navigation:
  parent: _index.md
  title: 爆破模拟仓
  icon: ae_crystal_industries:blasting_simulation_chamber
  position: 030
item_ids:
  - ae_crystal_industries:blasting_simulation_chamber
---

<Row gap="1">
    <BlockImage id="blasting_simulation_chamber" p:active="true" scale="8" />
</Row>

# 爆破模拟仓

**爆破模拟仓** 是用于处理 *世界交互* 配方的方块。

对于爆炸处理配方（如<ItemLink id="ae2:quantum_entangled_singularity" />），将原料与<ItemLink id="minecraft:tnt" />或<ItemLink id="ae2:tiny_tnt" />一同放置于左侧输入格内，模拟仓将消耗 100AE 与处理次数（若无处理次数，则消耗爆炸物进行填充）瞬间完成配方处理，并冷却两秒半（50刻）再进行下一次处理。

一个<ItemLink id="minecraft:tnt" />可填充 10 点处理次数，一个<ItemLink id="ae2:tiny_tnt" />可填充 4 点。

<Color id="red">**注意**</Color>：任何不参与爆破配方的物品将会在进行爆破配方处理时销毁！

也可以插入流体原料卡进行浸入配方处理。浸入配方不会销毁物品，不消耗处理次数，且优先于爆破配方处理。

## 升级

每张<ItemLink id="ae2:energy_card" />减少半秒（10刻）冷却，最多降低至半秒（10刻）。

插入流体原料卡可以处理浸入配方。

## 配置

物品可以填充的配方处理次数数值由 *ae_crystal_industries:blasting_fuel* 数据映射定义，因此数据包可以添加爆炸物或修改其填充数量。

## 配方
<RecipeFor id="blasting_simulation_chamber" />