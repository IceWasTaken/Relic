package net.ice.curio.library.opengl.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.Storage;
import net.ice.curio.graphics.StorageAllocator;
import net.ice.curio.graphics.StorageLayout;

import java.util.HashMap;
import java.util.Map;

public class GLStorageAllocator extends StorageAllocator {

	private Map<String, GLShaderStorage> storageMap;
	private final GraphicsContext context;

	public GLStorageAllocator(GraphicsContext context) {
		this.context = context;
		storageMap = new HashMap<>();
	}

	@Override
	public Storage[] create(String name, int count, StorageLayout storageLayout) {
		GLShaderStorage[] storages = new GLShaderStorage[count];

		for (int i = 0; i < count; i++) {
			storages[i] = new GLShaderStorage(context, storageLayout);
			storageMap.put(name, storages[i]);
		}

		return storages;
	}

	@Override
	public Storage get(String id) {
		return storageMap.get(id);
	}

	@Override
	public Storage get(String id, int index) {
		return null;
	}
}
