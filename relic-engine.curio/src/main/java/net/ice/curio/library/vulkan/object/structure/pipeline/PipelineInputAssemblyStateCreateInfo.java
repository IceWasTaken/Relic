package net.ice.curio.library.vulkan.object.structure.pipeline;

import net.ice.curio.library.vulkan.object.structure.struct.PNext;
import net.ice.curio.library.vulkan.object.structure.struct.VulkanStruct;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkPipelineInputAssemblyStateCreateInfo;

import static org.lwjgl.vulkan.VK10.VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST;
import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_PIPELINE_INPUT_ASSEMBLY_STATE_CREATE_INFO;

public class PipelineInputAssemblyStateCreateInfo implements VulkanStruct<VkPipelineInputAssemblyStateCreateInfo> {

	private PNext<?> pNext;
	private int flags = 0;
	private int topology = VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST;
	private boolean primitiveRestartEnable = false;

	public PipelineInputAssemblyStateCreateInfo pNext(PNext<?> pNext) {
		this.pNext = pNext;
		return this;
	}

	public PipelineInputAssemblyStateCreateInfo flags(int flags) {
		this.flags = flags;
		return this;
	}

	public PipelineInputAssemblyStateCreateInfo topology(int topology) {
		this.topology = topology;
		return this;
	}

	public PipelineInputAssemblyStateCreateInfo primitiveRestartEnable(boolean primitiveRestartEnable) {
		this.primitiveRestartEnable = primitiveRestartEnable;
		return this;
	}

	@Override
	public VkPipelineInputAssemblyStateCreateInfo createStruct(MemoryStack stack) {
		return VkPipelineInputAssemblyStateCreateInfo
				.calloc(stack)
				.sType(VK_STRUCTURE_TYPE_PIPELINE_INPUT_ASSEMBLY_STATE_CREATE_INFO)
				.pNext(pNext != null ? pNext.createStruct(stack).address() : 0)
				.flags(flags)
				.topology(topology)
				.primitiveRestartEnable(primitiveRestartEnable);
	}
}
