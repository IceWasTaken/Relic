package net.ice.curio.library.vulkan.object.structure.struct;

import org.lwjgl.system.MemoryStack;

public interface VulkanStruct<T> {

	T createStruct(MemoryStack stack);

}
