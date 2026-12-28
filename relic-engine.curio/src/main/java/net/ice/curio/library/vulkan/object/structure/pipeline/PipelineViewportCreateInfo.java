package net.ice.curio.library.vulkan.object.structure.pipeline;

import net.ice.curio.library.vulkan.object.structure.struct.VulkanStruct;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.Pointer;
import org.lwjgl.vulkan.VkPipelineViewportStateCreateInfo;
import org.lwjgl.vulkan.VkRect2D;
import org.lwjgl.vulkan.VkViewport;

import static org.lwjgl.vulkan.VK10.VK_STRUCTURE_TYPE_PIPELINE_VIEWPORT_STATE_CREATE_INFO;

public class PipelineViewportCreateInfo implements VulkanStruct<VkPipelineViewportStateCreateInfo> {

	private PipelineViewportCreateInfoPNext<?> pNext;
	private int flags;
	private int viewportCount = 1;
	private VkViewport.Buffer viewports;
	private int scissorCount = 1;
	private VkRect2D.Buffer scissors;

	public PipelineViewportCreateInfo pNext(PipelineViewportCreateInfoPNext<?> pNext) {
		this.pNext = pNext;
		return this;
	}

	public PipelineViewportCreateInfo flags(int flags) {
		this.flags = flags;
		return this;
	}

	public PipelineViewportCreateInfo viewportCount(int viewportCount) {
		this.viewportCount = viewportCount;
		return this;
	}

	public PipelineViewportCreateInfo viewports(VkViewport.Buffer viewports) {
		this.viewports = viewports;
		return this;
	}

	public PipelineViewportCreateInfo scissorCount(int scissorCount) {
		this.scissorCount = scissorCount;
		return this;
	}

	public PipelineViewportCreateInfo scissors(VkRect2D.Buffer scissors) {
		this.scissors = scissors;
		return this;
	}

	@Override
	public VkPipelineViewportStateCreateInfo createStruct(MemoryStack stack) {
		return VkPipelineViewportStateCreateInfo
				.calloc(stack)
				.sType(VK_STRUCTURE_TYPE_PIPELINE_VIEWPORT_STATE_CREATE_INFO)
				.pNext(pNext != null ? pNext.createStruct(stack).address() : 0)
				.flags(flags)
				.viewportCount(viewportCount)
				.pViewports(viewports)
				.scissorCount(scissorCount)
				.pScissors(scissors);


	}

	public interface PipelineViewportCreateInfoPNext<T extends Pointer> extends VulkanStruct<T> {

		T createStruct(MemoryStack stack);

	}
}
