package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.PushConstant;
import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.curio.graphics.object.pipeline.Shader;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.utils.VulkanUtils;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.*;
import org.tinylog.Logger;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.List;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.*;
import static org.lwjgl.vulkan.EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_PIPELINE_RENDERING_CREATE_INFO;

public class VkPipeline extends Pipeline implements VkPipelineSource {

	private static final ByteBuffer SHADER_ENTRY_POINT = MemoryUtil.memUTF8("main");

	private final long vkPipeline;
	private final long vkPipelineLayout;

	private final IntBuffer colorFormatsBuff;

	public VkPipeline(VulkanContext context, PipelineBuilder pipeline) {
		super(context, pipeline);

		Logger.debug("Creating new graphics pipeline");

		try(MemoryStack stack = MemoryStack.stackPush()) {
			int renderPassAttachmentsCount;
			VkPipelineRenderingCreateInfo renderingCreateInfo;

			if(pipeline.drawTo() == null) {
				renderPassAttachmentsCount = pipeline.renderPassAttachments().getAttachments().size();

				colorFormatsBuff = stack.mallocInt(renderPassAttachmentsCount);
				for(Attachment attachment : pipeline.renderPassAttachments().getAttachments()) {
					colorFormatsBuff.put(VulkanUtils.getFormat(attachment.getFormat()));
				}
				colorFormatsBuff.flip();

				renderingCreateInfo = VkPipelineRenderingCreateInfo.calloc(stack)
						.sType(VK_STRUCTURE_TYPE_PIPELINE_RENDERING_CREATE_INFO)
						.colorAttachmentCount(colorFormatsBuff.remaining())
						.pColorAttachmentFormats(colorFormatsBuff);

				if(pipeline.depthState() != null) {
					renderingCreateInfo.depthAttachmentFormat(VulkanUtils.getFormat(pipeline.renderPassAttachments().getDepthFormat()));
				}
			} else {
				VkPipeline vkPipeline = (VkPipeline) pipeline.drawTo().getPipeline();
				renderPassAttachmentsCount = vkPipeline.pipelineInfo.renderPassAttachments().getAttachments().size();

				colorFormatsBuff = stack.mallocInt(renderPassAttachmentsCount);
				for(Attachment attachment : vkPipeline.pipelineInfo.renderPassAttachments().getAttachments()) {
					colorFormatsBuff.put(VulkanUtils.getFormat(attachment.getFormat()));
				}
				colorFormatsBuff.flip();

				renderingCreateInfo = VkPipelineRenderingCreateInfo.calloc(stack)
						.sType(VK_STRUCTURE_TYPE_PIPELINE_RENDERING_CREATE_INFO)
						.colorAttachmentCount(colorFormatsBuff.remaining())
						.pColorAttachmentFormats(colorFormatsBuff);

				if(vkPipeline.pipelineInfo.depthState() != null) {
					renderingCreateInfo.depthAttachmentFormat(VulkanUtils.getFormat(vkPipeline.pipelineInfo.renderPassAttachments().getDepthFormat()));
				}
			}

			VkPipelineColorBlendStateCreateInfo colorBlendState = VkPipelineColorBlendStateCreateInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_PIPELINE_COLOR_BLEND_STATE_CREATE_INFO)
					.pAttachments(createVkPipelineColorBlendAttachmentState(stack, pipeline, renderPassAttachmentsCount));

			VkPipelineMultisampleStateCreateInfo multisampleState = VkPipelineMultisampleStateCreateInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_PIPELINE_MULTISAMPLE_STATE_CREATE_INFO)
					.rasterizationSamples(VK_SAMPLE_COUNT_1_BIT);

			DescriptorSetLayout[] descSetLayouts = createLayout(pipeline.storageLayouts());
			int numLayouts = descSetLayouts.length;
			LongBuffer ppLayout = stack.mallocLong(numLayouts);
			for (int i = 0; i < numLayouts; i++) {
				ppLayout.put(i, descSetLayouts[i].getVkDescriptorSetLayout());
			}

			VkPushConstantRange.Buffer ranges = null;
			List<PushConstant> pushConstants = pipeline.pushConstants();
			int count = pushConstants.size();
			if(count > 0) {
				ranges = VkPushConstantRange.calloc(count, stack);
				int i = 0;
				int offset = 0;
				for(PushConstant pushConstant : pushConstants) {
					ranges.get(i)
							.stageFlags(pushConstant.stage())
							.size(pushConstant.size())
							.offset(offset);

					offset += pushConstant.size();
					i++;
				}
			}

			VkPipelineLayoutCreateInfo layoutCreateInfo = VkPipelineLayoutCreateInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_PIPELINE_LAYOUT_CREATE_INFO)
					.pSetLayouts(ppLayout)
					.pPushConstantRanges(ranges);

			LongBuffer handleBuffer = stack.mallocLong(1);
			checkVulkan(context.getDevice().createPipelineLayout(layoutCreateInfo, handleBuffer), "Failed to create pipeline layout");
			this.vkPipelineLayout = handleBuffer.get(0);

			VkRenderPassInput renderPassInput = pipeline.renderPassInput() != null ? (VkRenderPassInput) pipeline.renderPassInput() : null;

			VkGraphicsPipelineCreateInfo.Buffer pipelineCreateInfo = VkGraphicsPipelineCreateInfo.calloc(1, stack)
					.sType(VK_STRUCTURE_TYPE_GRAPHICS_PIPELINE_CREATE_INFO)
					.pStages(createShaderStage(context, stack, pipeline.programName()))
					.pVertexInputState(renderPassInput != null ? renderPassInput.getVertexInputCreateInfo() : VkPipelineVertexInputStateCreateInfo.calloc(stack).sType$Default())
					.pInputAssemblyState(createVkPipelineInputAssemblyState(stack, pipeline))
					.pViewportState(createVkPipelineViewportState(stack, pipeline))
					.pRasterizationState(createVkPipelineRasterizationState(stack, pipeline))
					.pDynamicState(createVkPipelineDynamicState(stack, pipeline))

					.pColorBlendState(colorBlendState)
					.pMultisampleState(multisampleState)
					.layout(vkPipelineLayout)
					.pNext(renderingCreateInfo);

			if(pipeline.depthState() != null) {
				pipelineCreateInfo.pDepthStencilState(createVkPipelineDepthStencilState(stack, pipeline));
			}

			checkVulkan(context.getDevice().createGraphicsPipeline(context.getPipelineCache().getVkPipelineCache(), pipelineCreateInfo, handleBuffer), "Failed to create pipeline");
			this.vkPipeline = handleBuffer.get(0);

			VkDebugUtilsObjectNameInfoEXT nameInfo = VkDebugUtilsObjectNameInfoEXT.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT)
					.objectType(VK_OBJECT_TYPE_PIPELINE)
					.objectHandle(vkPipeline)
					.pObjectName(stack.UTF8(pipeline.programName()));

			context.getDevice().setObjectName(nameInfo);
		}
	}

	private VkPipelineShaderStageCreateInfo.Buffer createShaderStage(VulkanContext context, MemoryStack stack, String programName) {
		List<VkShader> shaders = VkShader.loadProgram(context, programName);

		VkPipelineShaderStageCreateInfo.Buffer stages = VkPipelineShaderStageCreateInfo.calloc(shaders.size(), stack);

		int i = 0;
		for(VkShader shader : shaders) {
			stages.get(i)
					.sType(VK_STRUCTURE_TYPE_PIPELINE_SHADER_STAGE_CREATE_INFO)
					.stage(getStage(shader.getType()))
					.module(shader.getHandle())
					.pName(SHADER_ENTRY_POINT);

			i++;
		}

		return stages;
	}

	private VkPipelineInputAssemblyStateCreateInfo createVkPipelineInputAssemblyState(MemoryStack stack, PipelineBuilder pipeline) {
		return VkPipelineInputAssemblyStateCreateInfo.calloc(stack)
				.sType(VK_STRUCTURE_TYPE_PIPELINE_INPUT_ASSEMBLY_STATE_CREATE_INFO)
				.flags(0)
				.topology(VulkanUtils.getPrimitiveType(pipeline.primitiveType()));
	}

	private VkPipelineViewportStateCreateInfo createVkPipelineViewportState(MemoryStack stack, PipelineBuilder pipeline) {
		return VkPipelineViewportStateCreateInfo.calloc(stack)
				.sType(VK_STRUCTURE_TYPE_PIPELINE_VIEWPORT_STATE_CREATE_INFO)
				.viewportCount(1)
				.scissorCount(1);
	}

	private VkPipelineRasterizationStateCreateInfo createVkPipelineRasterizationState(MemoryStack stack, PipelineBuilder pipeline) {
		return VkPipelineRasterizationStateCreateInfo.calloc(stack)
				.sType(VK_STRUCTURE_TYPE_PIPELINE_RASTERIZATION_STATE_CREATE_INFO)
				.polygonMode(VulkanUtils.getPolygonMode(pipeline.rasterizationState().polygonMode()))
				.frontFace(VulkanUtils.getFrontFace(pipeline.rasterizationState().frontFace()))
				.cullMode(VulkanUtils.getCullMode(pipeline.rasterizationState().cullMode()))
				.depthClampEnable(pipeline.rasterizationState().clampDepth())
				.lineWidth(pipeline.rasterizationState().lineWidth());
	}

	private VkPipelineDepthStencilStateCreateInfo createVkPipelineDepthStencilState(MemoryStack stack, PipelineBuilder pipeline) {
		VkPipelineDepthStencilStateCreateInfo depthStencilState = null;
		if(pipeline.depthState() != null){
			depthStencilState = VkPipelineDepthStencilStateCreateInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_PIPELINE_DEPTH_STENCIL_STATE_CREATE_INFO)
					.depthTestEnable(pipeline.depthState().depthTest())
					.depthWriteEnable(pipeline.depthState().depthWrite())
					.depthBoundsTestEnable(pipeline.depthState().depthWrite())
					.stencilTestEnable(pipeline.depthState().stencilTest())
					.depthCompareOp(VulkanUtils.getCompareFunction(pipeline.depthState().compareFunction()));
		}

		return depthStencilState;
	}

	private VkPipelineDynamicStateCreateInfo createVkPipelineDynamicState(MemoryStack stack, PipelineBuilder pipeline) {
		return VkPipelineDynamicStateCreateInfo.calloc(stack)
				.sType(VK_STRUCTURE_TYPE_PIPELINE_DYNAMIC_STATE_CREATE_INFO)
				.pDynamicStates(stack.ints(
						VK_DYNAMIC_STATE_VIEWPORT,
						VK_DYNAMIC_STATE_SCISSOR
				));
	}

	private VkPipelineColorBlendAttachmentState.Buffer createVkPipelineColorBlendAttachmentState(MemoryStack stack, PipelineBuilder pipeline, int count) {
		VkPipelineColorBlendAttachmentState.Buffer blendAttachmentState = VkPipelineColorBlendAttachmentState.calloc(count, stack);
		for (int i = 0; i < count; i++) {
			blendAttachmentState.get(i)
					.colorWriteMask(VK_COLOR_COMPONENT_R_BIT | VK_COLOR_COMPONENT_G_BIT | VK_COLOR_COMPONENT_B_BIT | VK_COLOR_COMPONENT_A_BIT)
					.blendEnable(pipeline.blendingState().blend());

			if(pipeline.blendingState().blend()) {
				blendAttachmentState.get(i)
						.colorBlendOp(getBlendingEquation(pipeline.blendingState().colorBlendingEquation()))
						.alphaBlendOp(getBlendingEquation(pipeline.blendingState().alphaBlendingEquation()))
						.srcColorBlendFactor(getBlendingFactor(pipeline.blendingState().sourceColorBlendingFactor()))
						.dstColorBlendFactor(getBlendingFactor(pipeline.blendingState().destinationColorBlendingFactor()))
						.srcAlphaBlendFactor(getBlendingFactor(pipeline.blendingState().sourceAlphaBlendingFactor()))
						.dstAlphaBlendFactor(getBlendingFactor(pipeline.blendingState().destinationAlphaBlendingFactor()));
			}
		}

		return blendAttachmentState;
	}




	@Override
	public void bindPipeline(boolean clear) {

	}

	@Override
	public void updateViewport() {

	}

	@Override
	public void updateScissor() {

	}

	@Override
	public void resize(int width, int height) {

	}

	public void cleanup(VulkanContext context) {
		Logger.debug("[VkPipeline]: Destroying pipeline]");
		vkDestroyPipelineLayout(context.getDevice().getVkDevice(), vkPipelineLayout, null);
		//vkDestroyPipeline(context.getDevice().getVkDevice(), vkPipeline, null);
	}

	private int getStage(Shader.Type shaderType) {
		return switch (shaderType) {
			case VERTEX -> VK_SHADER_STAGE_VERTEX_BIT;
			case FRAGMENT -> VK_SHADER_STAGE_FRAGMENT_BIT;
			case GEOMETRY -> VK_SHADER_STAGE_GEOMETRY_BIT;
			case COMPUTE -> VK_SHADER_STAGE_COMPUTE_BIT;
			case SPV -> 0;
		};
	}

	@Override
	public long getHandle() {
		return vkPipeline;
	}

	@Override
	public long getVkPipelineLayout() {
		return vkPipelineLayout;
	}


	private DescriptorSetLayout[] createLayout(StorageLayout[] storageLayouts) {
		DescriptorSetLayout[] result = new DescriptorSetLayout[storageLayouts.length];
		for(int i = 0; i < storageLayouts.length; i++) {
			result[i] = (DescriptorSetLayout) storageLayouts[i];
		}

		return result;
	}
}
