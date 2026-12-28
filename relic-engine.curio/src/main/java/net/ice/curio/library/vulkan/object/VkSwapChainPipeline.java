package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.curio.graphics.object.pipeline.Shader;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.structure.pipeline.PipelineInputAssemblyStateCreateInfo;
import net.ice.curio.library.vulkan.object.structure.pipeline.PipelineRasterizationStateCreateInfo;
import net.ice.curio.library.vulkan.object.structure.pipeline.PipelineViewportCreateInfo;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.*;
import org.tinylog.Logger;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.List;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.VK10.*;

public class VkSwapChainPipeline extends Pipeline implements VkPipelineSource {

	private static final ByteBuffer SHADER_ENTRY_POINT = MemoryUtil.memUTF8("main");

	private final long vkPipeline;
	private final long vkPipelineLayout;

	public VkSwapChainPipeline(VulkanContext context, PipelineBuilder builder) {
		super(context, builder);

		Logger.debug("Creating swap chain pipeline");

		try(MemoryStack stack = MemoryStack.stackPush()) {
			PipelineViewportCreateInfo viewportCreateInfo = new PipelineViewportCreateInfo();
			PipelineInputAssemblyStateCreateInfo assemblyStateCreateInfo = new PipelineInputAssemblyStateCreateInfo().topology(VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST);
			PipelineRasterizationStateCreateInfo rasterState = new PipelineRasterizationStateCreateInfo();

			VkPipelineMultisampleStateCreateInfo multisampleState = VkPipelineMultisampleStateCreateInfo.calloc(stack)
					.sType$Default()
					.rasterizationSamples(VK_SAMPLE_COUNT_1_BIT);

			VkPipelineDynamicStateCreateInfo dynamicStates = VkPipelineDynamicStateCreateInfo.calloc(stack)
					.sType$Default()
					.pDynamicStates(stack.ints(
							VK_DYNAMIC_STATE_VIEWPORT,
							VK_DYNAMIC_STATE_SCISSOR
					));

			IntBuffer colorFormatsBuff = stack.mallocInt(1).put(0, context.getSurface().getSurfaceFormat().imageFormat());
			VkPipelineRenderingCreateInfo rendCreateInfo = VkPipelineRenderingCreateInfo.calloc(stack)
					.sType$Default()
					.colorAttachmentCount(1)
					.pColorAttachmentFormats(colorFormatsBuff);

			VkPipelineColorBlendAttachmentState.Buffer blendAttState = VkPipelineColorBlendAttachmentState.calloc(1, stack);
			blendAttState.get(0).colorWriteMask(VK_COLOR_COMPONENT_R_BIT | VK_COLOR_COMPONENT_G_BIT | VK_COLOR_COMPONENT_B_BIT | VK_COLOR_COMPONENT_A_BIT).blendEnable(false);

			VkPipelineColorBlendStateCreateInfo colorBlendState = VkPipelineColorBlendStateCreateInfo.calloc(stack)
					.sType$Default()
					.pAttachments(blendAttState);

			DescriptorSetLayout[] descSetLayouts = createLayout(builder.storageLayouts());
			int numLayouts = descSetLayouts != null ? descSetLayouts.length : 0;
			LongBuffer ppLayout = stack.mallocLong(numLayouts);
			for (int i = 0; i < numLayouts; i++) {
				ppLayout.put(i, descSetLayouts[i].getVkDescriptorSetLayout());
			}

			VkPipelineLayoutCreateInfo pipelineLayoutCreateInfo = VkPipelineLayoutCreateInfo.calloc(stack)
					.sType$Default()
					.pSetLayouts(ppLayout)
					.pPushConstantRanges(null);

			LongBuffer b = stack.mallocLong(1);
			checkVulkan(context.getDevice().createPipelineLayout(pipelineLayoutCreateInfo, b), "Failed to create pipeline layout");
			vkPipelineLayout = b.get(0);

			VkGraphicsPipelineCreateInfo.Buffer pipeline = VkGraphicsPipelineCreateInfo.calloc(1, stack)
					.sType$Default()
					.pStages(createShaderStage(context, stack, builder.programName()))
					.pVertexInputState(VkPipelineVertexInputStateCreateInfo.calloc().sType$Default())
					.pInputAssemblyState(assemblyStateCreateInfo.createStruct(stack))
					.pViewportState(viewportCreateInfo.createStruct(stack))
					.pRasterizationState(rasterState.createStruct(stack))
					.pColorBlendState(colorBlendState)
					.pMultisampleState(multisampleState)
					.pDynamicState(dynamicStates)
					.layout(vkPipelineLayout)
					.pNext(rendCreateInfo);

			b = stack.mallocLong(1);
			checkVulkan(context.getDevice().createGraphicsPipeline(context.getPipelineCache().getVkPipelineCache(), pipeline, b), "Failed to create pipeline");
			this.vkPipeline = b.get(0);
		}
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

	@Override
	public long getHandle() {
		return vkPipeline;
	}

	@Override
	public long getVkPipelineLayout() {
		return vkPipelineLayout;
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

	private DescriptorSetLayout[] createLayout(StorageLayout[] storageLayouts) {
		DescriptorSetLayout[] result = new DescriptorSetLayout[storageLayouts.length];
		for(int i = 0; i < storageLayouts.length; i++) {
			result[i] = (DescriptorSetLayout) storageLayouts[i];
 		}

		return result;
	}
}
