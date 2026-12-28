package net.ice.curio.graphics;

public abstract class StorageAllocator {

	public abstract Storage[] create(String name, int count, StorageLayout storageLayout);
	public abstract Storage get(String id);
	public abstract Storage get(String id, int index);

}
