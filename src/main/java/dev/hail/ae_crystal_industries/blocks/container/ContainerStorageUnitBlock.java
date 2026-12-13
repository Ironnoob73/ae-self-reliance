package dev.hail.ae_crystal_industries.blocks.container;

/**
 * By Deepseek V4.1 flash
 * Provides item capacity to a container. The capacity is a plain item count, not a type-limited byte count.
 */
public class ContainerStorageUnitBlock extends AbstractContainerBlock<ContainerStorageUnitBlockEntity> {

    private final long capacity;

    public ContainerStorageUnitBlock(long capacity) {
        this.capacity = capacity;
    }

    public long getCapacity() {
        return capacity;
    }
}
