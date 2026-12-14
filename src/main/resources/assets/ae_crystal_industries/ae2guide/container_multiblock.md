---
navigation:
  parent: _index.md
  title: Container Multiblock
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
    <ImportStructure src="assets/structures/container.snbt" />
    <IsometricCamera yaw="195" pitch="30" />
</GameScene>
<Row>
    <BlockImage id="container_storage_1k" scale="4" />
    <BlockImage id="container_access" scale="4" />
    <BlockImage id="container_interface" scale="4" />
    <BlockImage id="container_unit" scale="4" />
</Row>

# Container

**Container** is a multiblock structure that allows for the storage and retrieval of items without requiring a power supply. It is constructed in the same way as a [CPU](ae2:items-blocks-machines/crafting_cpu_multiblock.md).

# Container Unit

<BlockImage id="container_unit" scale="4" />

(Optional) Container Units are used solely to fill gaps within the container structure.

<RecipeFor id="container_unit" />

# Container Storage Unit

<Row>
    <BlockImage id="container_storage_1k" scale="4" />
    <BlockImage id="container_storage_4k" scale="4" />
    <BlockImage id="container_storage_16k" scale="4" />
    <BlockImage id="container_storage_64k" scale="4" />
    <BlockImage id="container_storage_256k" scale="4" />
</Row>

(Required) Container Storage Units provide storage capacity within a Container structure, with items stored directly inside them.

There are no restrictions on the types or stacking quantities of stored items, only the total number of items is limited.

| Block                                                                 | Capacity |
|-----------------------------------------------------------------------|----------|
| <ItemImage id="container_storage_1k" /> 1k Container Storage Unit     | 1024     |
| <ItemImage id="container_storage_4k" /> 4k Container Storage Unit     | 4096     |
| <ItemImage id="container_storage_16k" /> 16k Container Storage Unit   | 16,384   |
| <ItemImage id="container_storage_64k" /> 64k Container Storage Unit   | 65,536   |
| <ItemImage id="container_storage_256k" /> 256k Container Storage Unit | 262,144  |

<Row>
    <RecipeFor id="container_storage_1k" />
    <RecipeFor id="container_storage_4k" />
    <RecipeFor id="container_storage_16k" />
    <RecipeFor id="container_storage_64k" />
    <RecipeFor id="container_storage_256k" />
</Row>

# Container Access Unit

<BlockImage id="container_access" scale="4" />

(Optional) Container Access Units allows players to directly store or retrieve items from the Container, without such a unit, it is impossible to open the Container's storage interface.

<RecipeFor id="container_access" />

# Container Interface Unit

<BlockImage id="container_interface" scale="4" />

(Optional) Container Interface unit enables automated access to Containers, or allows storage within a Container to be directly integrated into the AE network.

<RecipeFor id="container_interface" />