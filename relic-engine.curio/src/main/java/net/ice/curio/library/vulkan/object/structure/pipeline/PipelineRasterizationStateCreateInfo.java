package net.ice.curio.library.vulkan.object.structure.pipeline;

import net.ice.curio.library.vulkan.object.structure.struct.PNext;
import net.ice.curio.library.vulkan.object.structure.struct.VulkanStruct;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkPipelineRasterizationStateCreateInfo;

import static org.lwjgl.vulkan.VK10.*;

public class PipelineRasterizationStateCreateInfo implements VulkanStruct<VkPipelineRasterizationStateCreateInfo> {

	private PNext<?> pNext;
	private int flags = 0;
	private boolean depthClampEnable = false;
	private boolean rasterizerDiscardEnable;
	private int polygonMode = VK_POLYGON_MODE_FILL;
	private int cullMode = VK_CULL_MODE_NONE;
	private int frontFace = VK_FRONT_FACE_CLOCKWISE;
	private boolean depthBiasEnable;
	private float depthBiasConstantFactor;
	private float depthBiasClamp;
	private float depthBiasSlopeFactor;
	private float lineWidth = 1.0f;

	public PipelineRasterizationStateCreateInfo pNext(PNext<?> pNext) {
		this.pNext = pNext;
		return this;
	}

	public PipelineRasterizationStateCreateInfo flags(int flags) {
		this.flags = flags;
		return this;
	}

	public PipelineRasterizationStateCreateInfo depthClampEnable(boolean depthClampEnable) {
		this.depthClampEnable = depthClampEnable;
		return this;
	}

	public PipelineRasterizationStateCreateInfo rasterizerDiscardEnable(boolean rasterizerDiscardEnable) {
		this.rasterizerDiscardEnable = rasterizerDiscardEnable;
		return this;
	}

	public PipelineRasterizationStateCreateInfo polygonMode(int polygonMode) {
		this.polygonMode = polygonMode;
		return this;
	}

	public PipelineRasterizationStateCreateInfo cullMode(int cullMode) {
		this.cullMode = cullMode;
		return this;
	}

	public PipelineRasterizationStateCreateInfo frontFace(int frontFace) {
		this.frontFace = frontFace;
		return this;
	}

	public PipelineRasterizationStateCreateInfo depthBiasEnable(boolean depthBiasEnable) {
		this.depthBiasEnable = depthBiasEnable;
		return this;
	}

	public PipelineRasterizationStateCreateInfo depthBiasConstantFactor(float depthBiasConstantFactor) {
		this.depthBiasConstantFactor = depthBiasConstantFactor;
		return this;
	}

	public PipelineRasterizationStateCreateInfo depthBiasClamp(float depthBiasClamp) {
		this.depthBiasClamp = depthBiasClamp;
		return this;
	}

	public PipelineRasterizationStateCreateInfo depthBiasSlopeFactor(float depthBiasSlopeFactor) {
		this.depthBiasSlopeFactor = depthBiasSlopeFactor;
		return this;
	}

	public PipelineRasterizationStateCreateInfo lineWidth(float lineWidth) {
		this.lineWidth = lineWidth;
		return this;
	}

	@Override
	public VkPipelineRasterizationStateCreateInfo createStruct(MemoryStack stack) {
		return VkPipelineRasterizationStateCreateInfo
				.calloc(stack)
				.sType(VK_STRUCTURE_TYPE_PIPELINE_RASTERIZATION_STATE_CREATE_INFO)
				.pNext(pNext != null ? pNext.createStruct(stack).address() : 0)
				.flags(flags)
				.depthClampEnable(depthClampEnable)
				.rasterizerDiscardEnable(rasterizerDiscardEnable)
				.polygonMode(polygonMode)
				.cullMode(cullMode)
				.frontFace(frontFace)
				.depthBiasEnable(depthBiasEnable)
				.depthBiasConstantFactor(depthBiasConstantFactor)
				.depthBiasClamp(depthBiasClamp)
				.depthBiasSlopeFactor(depthBiasSlopeFactor)
				.lineWidth(lineWidth);
	}
}
