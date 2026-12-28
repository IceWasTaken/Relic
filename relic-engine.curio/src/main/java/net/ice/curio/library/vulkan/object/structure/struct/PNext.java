package net.ice.curio.library.vulkan.object.structure.struct;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.Pointer;

public interface PNext<T extends Pointer> extends VulkanStruct<T> {

	T createStruct(MemoryStack stack);

}
