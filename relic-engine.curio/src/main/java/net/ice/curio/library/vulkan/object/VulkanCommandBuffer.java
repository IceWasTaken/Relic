package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.CommandPool;
import net.ice.curio.graphics.RenderPassAttachments;
import net.ice.curio.graphics.RenderingInfo;
import net.ice.curio.graphics.memory.Fence;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.ImageBarrierContext;
import net.ice.curio.graphics.object.Queue;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.pass.RenderPass;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.structure.VulkanRenderingInfo;
import net.ice.curio.library.vulkan.object.texture.VulkanTexture;
import org.jspecify.annotations.NonNull;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import org.tinylog.Logger;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.LongBuffer;
import java.util.LinkedHashSet;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT;
import static org.lwjgl.vulkan.VK10.*;
import static org.lwjgl.vulkan.VK10.vkCmdDrawIndexed;
import static org.lwjgl.vulkan.VK13.*;

public class VulkanCommandBuffer extends CommandBuffer {

	private VkCommandBuffer vkCommandBuffer;
	private long handle;
	private boolean primary;
	private boolean oneTimeSubmit;

	private final VulkanContext context;

	public VulkanCommandBuffer(VulkanContext context, VkCommandPool pool, boolean primary, boolean oneTimeSubmit) {
		Logger.info("Creating command buffer");

		this.primary = primary;
		this.oneTimeSubmit = oneTimeSubmit;
		this.context = context;

		try (MemoryStack stack = MemoryStack.stackPush()) {
			VkCommandBufferAllocateInfo allocInfo = VkCommandBufferAllocateInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO)
					.commandPool(pool.getHandle())
					.level(primary ? VK_COMMAND_BUFFER_LEVEL_PRIMARY : VK_COMMAND_BUFFER_LEVEL_SECONDARY)
					.commandBufferCount(1);

			PointerBuffer pointerBuffer = stack.mallocPointer(1);
			checkVulkan(
					context.getDevice().allocateCommandBuffers(allocInfo, pointerBuffer),
					"Failed to create command buffers"
			);

			this.handle = pointerBuffer.get(0);

			this.vkCommandBuffer = context.getDevice().createCommandBuffer(pointerBuffer);
		}
	}

	@Override
	public void cleanup(CommandPool pool) {
		Logger.trace("Destroying command buffer");
		vkFreeCommandBuffers(context.getDevice().getVkDevice(), pool.getHandle(), vkCommandBuffer);
	}

	@Override
	public void beginRecording() {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			VkCommandBufferBeginInfo beginInfo = VkCommandBufferBeginInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO);

			if(oneTimeSubmit) {
				beginInfo.flags(VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT);
			}
			if(!primary) {
				beginInfo.pInheritanceInfo(VkCommandBufferInheritanceInfo.calloc(stack).sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_INHERITANCE_INFO));
			}

			checkVulkan(vkBeginCommandBuffer(vkCommandBuffer, beginInfo), "Failed to begin command buffer");
		}
	}

	@Override
	public void endRecording() {
		checkVulkan(vkEndCommandBuffer(vkCommandBuffer), "Failed to end command buffer");
	}

	@Override
	public void bindStorage(Pipeline pipeline, LinkedHashSet<String> storage) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			LongBuffer descSets = stack.mallocLong(storage.size());
			int i = 0;
			for (String str : storage) {
				descSets.put(i, context.storageAllocator.get(str).getHandle());
				i++;
			}

			if (pipeline instanceof VkPipelineSource vkPipelineSource) {
				vkCmdBindDescriptorSets(vkCommandBuffer, VK_PIPELINE_BIND_POINT_GRAPHICS, vkPipelineSource.getVkPipelineLayout(), 0, descSets, null);
			}
		}
	}

	@Override
	public void bindVertexBuffer(int firstBinding, Buffer[] buffers) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			LongBuffer bufferBuffer = stack.mallocLong(buffers.length);
			LongBuffer offsetBuffer = stack.mallocLong(buffers.length);

			for (Buffer buffer : buffers) {
				bufferBuffer.put(buffer.getHandle());
				offsetBuffer.put(0);
			}

			bufferBuffer.flip();
			offsetBuffer.flip();

			vkCmdBindVertexBuffers(vkCommandBuffer, firstBinding, bufferBuffer, offsetBuffer);
		}
	}

	@Override
	public void bindIndexBuffer(Buffer buffer, boolean useShort) {
		vkCmdBindIndexBuffer(vkCommandBuffer, buffer.getHandle(), 0, useShort ? VK_INDEX_TYPE_UINT16 : VK_INDEX_TYPE_UINT32);
	}

	@Override
	public void pushConstants(Pipeline pipeline, int stage, ByteBuffer storage) {
		VkPipeline vkPipeline = (VkPipeline) pipeline;
		vkCmdPushConstants(vkCommandBuffer, vkPipeline.getVkPipelineLayout(), stage, 0, storage);
	}

	@Override
	public void pushConstants(Pipeline pipeline, int stage, FloatBuffer storage) {
		VkPipeline vkPipeline = (VkPipeline) pipeline;
		vkCmdPushConstants(vkCommandBuffer, vkPipeline.getVkPipelineLayout(), stage, 0, storage);
	}

	public void reset() {
		vkResetCommandBuffer(vkCommandBuffer, VK_COMMAND_BUFFER_RESET_RELEASE_RESOURCES_BIT);
	}

	@Override
	public void submit(Queue queue) {
		Fence fence = context.createFence(true);
		fence.sync();
		queue.submit(this, null, null, fence);
		fence.waitSync();
		fence.destroy();
	}

	public void pipelineBarrier(VkDependencyInfo dependencyInfo) {
		vkCmdPipelineBarrier2(vkCommandBuffer, dependencyInfo);
	}

	@Override
	public void drawQuad() {
		vkCmdDraw(vkCommandBuffer, 3, 1, 0, 0);
	}

	@Override
	public void draw(RenderPass<?> pass, int count, int instanceCount, int firstVertex, int firstInstance) {
		vkCmdDraw(vkCommandBuffer, 3, 1, 0, 0);
	}

	@Override
	public void drawIndexed(RenderPass<?> pass, int count, int instanceCount, int firstIndex, int vertexOffset, int firstInstance) {
		vkCmdDrawIndexed(vkCommandBuffer, count, instanceCount, firstIndex, vertexOffset, firstInstance);
	}

	@Override
	public void drawIndirect(RenderPass<?> pass, Buffer buffer, int count) {
		vkCmdDrawIndexedIndirect(vkCommandBuffer, buffer.getHandle(), 0, count, VkDrawIndexedIndirectCommand.SIZEOF);
	}

	@Override
	public void colorImageBarrier(RenderPassAttachments attachments, ImageBarrierContext context) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			for (Attachment attachment : attachments.getAttachments()) {
				VkAttachment vkAttachment = (VkAttachment) attachment;
				VulkanTexture texture = (VulkanTexture) vkAttachment.getTexture();

				VkImageMemoryBarrier2.Buffer imageMemoryBarrier = VkImageMemoryBarrier2.calloc(1, stack)
						.sType(VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER_2)
						.oldLayout(context.oldLayout())
						.newLayout(context.newLayout())
						.srcStageMask(context.sourceStage())
						.dstStageMask(context.destinationStage())
						.srcAccessMask(context.sourceAccess())
						.dstAccessMask(context.destinationAccess())
						.subresourceRange(sr -> sr
								.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT)
								.baseMipLevel(0)
								.levelCount(VK_REMAINING_MIP_LEVELS)
								.baseArrayLayer(0)
								.layerCount(VK_REMAINING_ARRAY_LAYERS))
						.image(texture.getImageView().getVkImage());

				VkDependencyInfo dInfo = VkDependencyInfo.calloc(stack)
						.sType(VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
						.pImageMemoryBarriers(imageMemoryBarrier);

				vkCmdPipelineBarrier2(vkCommandBuffer, dInfo);
			}
		}
	}

	@Override
	public void colorImageBarrier(Attachment attachment, ImageBarrierContext context) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			VkSwapChainAttachment vkAttachment = (VkSwapChainAttachment) attachment;
			VulkanTexture texture = (VulkanTexture) vkAttachment.getTexture();

			VkImageMemoryBarrier2.Buffer imageMemoryBarrier = VkImageMemoryBarrier2.calloc(1, stack)
					.sType(VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER_2)
					.oldLayout(context.oldLayout())
					.newLayout(context.newLayout())
					.srcStageMask(context.sourceStage())
					.dstStageMask(context.destinationStage())
					.srcAccessMask(context.sourceAccess())
					.dstAccessMask(context.destinationAccess())
					.subresourceRange(sr -> sr
							.aspectMask(VK_IMAGE_ASPECT_COLOR_BIT)
							.baseMipLevel(0)
							.levelCount(VK_REMAINING_MIP_LEVELS)
							.baseArrayLayer(0)
							.layerCount(VK_REMAINING_ARRAY_LAYERS))
					.image(texture.getImageView().getVkImage());

			VkDependencyInfo dInfo = VkDependencyInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
					.pImageMemoryBarriers(imageMemoryBarrier);

			vkCmdPipelineBarrier2(vkCommandBuffer, dInfo);
		}
	}

	@Override
	public void depthImageBarrier(@NonNull RenderPassAttachments attachments, ImageBarrierContext context) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			if (attachments.getDepthAttachment() != null) {
				VkAttachment vkAttachment = (VkAttachment) attachments.getDepthAttachment();
				VulkanTexture texture = (VulkanTexture) vkAttachment.getTexture();

				if (texture.getHandle() == 0) {
					throw new RuntimeException("Texture handle is empty");
				}

				VkImageMemoryBarrier2.Buffer imageMemoryBarrier = VkImageMemoryBarrier2.calloc(1, stack)
						.sType(VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER_2)
						.oldLayout(context.oldLayout())
						.newLayout(context.newLayout())
						.srcStageMask(context.sourceStage())
						.dstStageMask(context.destinationStage())
						.srcAccessMask(context.sourceAccess())
						.dstAccessMask(context.destinationAccess())
						.subresourceRange(sr -> sr
								.aspectMask(VK_IMAGE_ASPECT_DEPTH_BIT)
								.baseMipLevel(0)
								.levelCount(VK_REMAINING_MIP_LEVELS)
								.baseArrayLayer(0)
								.layerCount(VK_REMAINING_ARRAY_LAYERS))
						.image(texture.getImageView().getVkImage());

				VkDependencyInfo dInfo = VkDependencyInfo.calloc(stack)
						.sType(VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
						.pImageMemoryBarriers(imageMemoryBarrier);

				vkCmdPipelineBarrier2(vkCommandBuffer, dInfo);
			} else {
				throw new RuntimeException("Attempted to perform an image barrier on a null attachment");
			}
		}
	}

	@Override
	public void pipelineBarrier(Object dependencyInfo) {
		vkCmdPipelineBarrier2(vkCommandBuffer, (VkDependencyInfo) dependencyInfo);
	}

	@Override
	public void transferBuffer(Buffer.TransferBuffer transferBuffer, int sourceOffset, int destinationOffset) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			VkBufferCopy.Buffer copyRegion = VkBufferCopy.calloc(1, stack)
					.srcOffset(sourceOffset)
					.dstOffset(destinationOffset)
					.size(transferBuffer.source().getSize());

			vkCmdCopyBuffer(vkCommandBuffer, transferBuffer.source().getHandle(), transferBuffer.destination().getHandle(), copyRegion);
		}
	}

//	@Override
//	public void preTransferBufferIndirectBarrier(Buffer buffer) {
//		try(MemoryStack stack = MemoryStack.stackPush()) {
//			VkBufferMemoryBarrier2.Buffer barrier = VkBufferMemoryBarrier2.calloc(1, stack)
//					.sType(VK_STRUCTURE_TYPE_BUFFER_MEMORY_BARRIER_2)
//					.srcStageMask(VK_PIPELINE_STAGE_2_COPY_BIT)
//					.dstStageMask(VK_PIPELINE_STAGE_2_DRAW_INDIRECT_BIT)
//					.srcAccessMask(0)
//					.dstAccessMask(VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT)
//					.srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
//					.dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
//					.buffer(buffer.getHandle())
//					.offset(0)
//					.size(VK_WHOLE_SIZE);
//
//			VkDependencyInfo dInfo = VkDependencyInfo.calloc(stack)
//					.sType(VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
//					.dependencyFlags(0)
//					.pBufferMemoryBarriers(barrier);
//
//			vkCmdPipelineBarrier2(vkCommandBuffer, dInfo);
//		}
//	}

	@Override
	public void postTransferBufferIndirectBarrier(Buffer buffer) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			VkBufferMemoryBarrier2.Buffer barrier = VkBufferMemoryBarrier2.calloc(1, stack)
					.sType(VK_STRUCTURE_TYPE_BUFFER_MEMORY_BARRIER_2)
					//wait for buffer to finish writing
					.srcStageMask(VK_PIPELINE_STAGE_2_COPY_BIT)
					.srcAccessMask(VK_ACCESS_2_TRANSFER_WRITE_BIT)
					//block drawing until changes are visible
					.dstStageMask(VK_PIPELINE_STAGE_2_DRAW_INDIRECT_BIT)
					.dstAccessMask(VK_ACCESS_2_INDIRECT_COMMAND_READ_BIT)
					.srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
					.dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
					.buffer(buffer.getHandle())
					.offset(0)
					.size(VK_WHOLE_SIZE);

			VkDependencyInfo dInfo = VkDependencyInfo.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
					.dependencyFlags(0)
					.pBufferMemoryBarriers(barrier);

			vkCmdPipelineBarrier2(vkCommandBuffer, dInfo);
		}
	}

	@Override
	public void bindPipeline(Pipeline pipeline, boolean clear) {
		vkCmdBindPipeline(vkCommandBuffer, VK_PIPELINE_BIND_POINT_GRAPHICS, pipeline.getHandle());
	}

	@Override
	public void beginRendering(RenderingInfo info) {
		if (info == null) {
			throw new IllegalArgumentException("Rendering info cannot be null");
		}

		VulkanRenderingInfo rInfo = (VulkanRenderingInfo) info;
		vkCmdBeginRendering(vkCommandBuffer, rInfo.getRenderingInfo());
	}

	@Override
	public void endRendering() {
		vkCmdEndRendering(vkCommandBuffer);
	}

	@Override
	public void updateViewport(Pipeline pipeline, RenderPassAttachments attachments, MemoryStack stack) {
		int width = attachments.getWidth();
		int height = attachments.getHeight();

		VkViewport.Buffer viewport = VkViewport.calloc(1, stack)
				.x(0)
				.y(height)
				.width(width)
				.height(-height)
				.minDepth(1.0f)
				.maxDepth(0.0f);

		vkCmdSetViewport(vkCommandBuffer, 0, viewport);
	}

	@Override
	public void updateScissor(Pipeline pipeline, RenderPassAttachments attachments, MemoryStack stack) {
		int width = attachments.getWidth();
		int height = attachments.getHeight();

		VkRect2D.Buffer scissor = VkRect2D.calloc(1, stack)
				.extent((ex) -> ex.width(width).height(height))
				.offset((off) -> off.x(0).y(0));

		vkCmdSetScissor(vkCommandBuffer, 0, scissor);
	}

	@Override
	public void submitToCommandBuffer(CommandBuffer primary) {
		VulkanCommandBuffer commandBuffer = (VulkanCommandBuffer) primary;
		vkCmdExecuteCommands(commandBuffer.vkCommandBuffer, vkCommandBuffer);
	}

	public VkCommandBufferSubmitInfo.Buffer createSubmitInfo(MemoryStack stack) {
		return VkCommandBufferSubmitInfo.calloc(1, stack)
				.sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_SUBMIT_INFO)
				.commandBuffer(vkCommandBuffer);
	}

	public VkCommandBuffer getVkCommandBuffer() {
		return vkCommandBuffer;
	}

	@Override
	public VulkanCommandBuffer setName(String name) {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			VkDebugUtilsObjectNameInfoEXT nameInfo = VkDebugUtilsObjectNameInfoEXT.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT)
					.objectType(VK_OBJECT_TYPE_COMMAND_BUFFER)
					.objectHandle(handle)
					.pObjectName(stack.UTF8(name));

			context.getDevice().setObjectName(nameInfo);
		}

		return this;
	}
}
