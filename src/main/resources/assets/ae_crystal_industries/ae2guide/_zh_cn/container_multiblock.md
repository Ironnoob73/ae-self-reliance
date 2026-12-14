---
navigation:
  parent: _index.md
  title: 集装箱多方块结构
  icon: ae_crystal_industries:container_storage_1k
  position: 040
item_ids:
  - ae_crystal_industries:container_unit
  - ae_crystal_industries:container_storage_1k
  - ae_crystal_industries:container_storage_4k
  - ae_crystal_industries:container_storage_16k
  - ae_crystal_industries:container_storage_64k
  - ae_crystal_industries:container_storage_256k
  - ae_crystal_industries:container_access
  - ae_crystal_industries:container_interface
---

<GameScene zoom="4">
    <ImportStructure src="../assets/structures/container.snbt" />
    <IsometricCamera yaw="195" pitch="30" />
</GameScene>
<Row>
    <BlockImage id="container_storage_1k" scale="4" />
    <BlockImage id="container_access" scale="4" />
    <BlockImage id="container_interface" scale="4" />
    <BlockImage id="container_unit" scale="4" />
</Row>

# 集装箱

**集装箱** 是一种无需通电即可存取物品的多方块结构。它的搭建方式与 [CPU](ae2:items-blocks-machines/crafting_cpu_multiblock.md) 相同。

# 集装单元

<BlockImage id="container_unit" scale="4" />

（可选）集装单元仅用于填补集装箱结构的空隙。

<RecipeFor id="container_unit" />

# 集装存储单元

<Row>
    <BlockImage id="container_storage_1k" scale="4" />
    <BlockImage id="container_storage_4k" scale="4" />
    <BlockImage id="container_storage_16k" scale="4" />
    <BlockImage id="container_storage_64k" scale="4" />
    <BlockImage id="container_storage_256k" scale="4" />
</Row>

（必需）集装存储单元为集装箱结构提供存储容量，物品将直接存储其中。

存储的物品不限种类及堆叠数量，仅限制个数。

| 方块                                                   | 容量（个）    |
|------------------------------------------------------|----------|
| <ItemImage id="container_storage_1k" /> 1k集装存储单元     | 1024     |
| <ItemImage id="container_storage_4k" /> 4k集装存储单元     | 4096     |
| <ItemImage id="container_storage_16k" /> 16k集装存储单元   | 16,384   |
| <ItemImage id="container_storage_64k" /> 64k集装存储单元   | 65,536   |
| <ItemImage id="container_storage_256k" /> 256k集装存储单元 | 262,144  |

<Row>
    <RecipeFor id="container_storage_1k" />
    <RecipeFor id="container_storage_4k" />
    <RecipeFor id="container_storage_16k" />
    <RecipeFor id="container_storage_64k" />
    <RecipeFor id="container_storage_256k" />
</Row>

# 集装访问单元

<BlockImage id="container_access" scale="4" />

（可选）集装访问单元允许玩家直接对集装箱进行物品存取，结构上若无集装访问单元则无法打开其存储界面。

<RecipeFor id="container_access" />

# 集装接口单元

<BlockImage id="container_interface" scale="4" />

（可选）集装接口单元可以对集装箱进行自动化存取，或是让集装箱结构内的存储直接接入ae网络。

<RecipeFor id="container_interface" />