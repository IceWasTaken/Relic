package net.ice.curio.library.opengl.object;

import net.ice.curio.graphics.*;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.pass.RenderPass;
import net.ice.curio.library.opengl.object.pipeline.GLPipeline;
import org.lwjgl.system.MemoryStack;

import java.util.LinkedHashSet;

import static net.ice.curio.library.opengl.util.GLUtil.checkGL;
import static org.lwjgl.opengl.ARBDirectStateAccess.glCopyNamedBufferSubData;
import static org.lwjgl.opengl.ARBMultiDrawIndirect.glMultiDrawElementsIndirect;
import static org.lwjgl.opengl.ARBShaderStorageBufferObject.GL_SHADER_STORAGE_BUFFER;
import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL30C.glBindBufferBase;
import static org.lwjgl.opengl.GL31C.GL_UNIFORM_BUFFER;
import static org.lwjgl.opengl.GL40C.GL_DRAW_INDIRECT_BUFFER;

//not an actual command buffer, just holds methods to opengl commands
public class GLCommandBuffer extends CommandBuffer {

	@Override
	public void bindStorage(Pipeline pipeline, LinkedHashSet<String> storage) {
		GLPipeline glPipeline = (GLPipeline) pipeline;

		try(MemoryStack stack = MemoryStack.stackPush()) {
			int i = 0;
			for(String str : storage) {
				Storage stor = GraphicsContext.getInstance().storageAllocator.get(str);
				int binding = stor.storageLayout.getLayouts()[0].binding();
				int buffer = Math.toIntExact(GraphicsContext.getInstance().storageAllocator.get(str).getHandle());
				StorageLayout.Type type = stor.storageLayout.getLayouts()[0].type();

				int glType = switch(type) {
                    case COMBINED_SAMPLER_BOUND -> 0;
                    case COMBINED_SAMPLER -> GL_SHADER_STORAGE_BUFFER;
                    case UNIFORM_BUFFER -> GL_UNIFORM_BUFFER;
                    case STORAGE_BUFFER -> GL_SHADER_STORAGE_BUFFER;
                };

				if(buffer != 0 && glType != 0) {
					glBindBufferBase(glType, i, buffer);
				} else if(glType == 0) {
					i--;
				}

				i++;
			}
		}
	}

	@Override
	public void pushConstants(Pipeline pipeline, int stage, Buffer buffer) {
		glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 10, buffer.getID());
	}

	@Override
	public void drawQuad() {
		//doesn't draw a quad
		//i will not be changing it
		glDrawArrays(GL_TRIANGLES, 0, 3);
	}

	@Override
	public void draw(RenderPass<?> pass, int count, int instanceCount, int firstVertex, int firstInstance) {
		glDrawArrays(pass.getPipeline().getPrimitiveType(), 0, count);
	}

	@Override
	public void drawIndexed(RenderPass<?> pass, int count, int instanceCount, int firstIndex, int vertexOffset, int firstInstance) {
		//should probably not force this to be GL_UNSIGNED_SHORT but im tired so you can go fuck yourself
		glDrawElements(pass.getPipeline().getPrimitiveType(), count, GL_UNSIGNED_SHORT, firstIndex * 2L);
	}

	@Override
	public void drawIndirect(RenderPass<?> pass, Buffer buffer, int count) {
		buffer.bind(GL_DRAW_INDIRECT_BUFFER);
		glMultiDrawElementsIndirect(pass.getPipeline().getPrimitiveType(), GL_UNSIGNED_INT, 0, count, 0);
	}

	@Override
	public void transferBuffer(Buffer.TransferBuffer transferBuffer, int sourceOffset, int destinationOffset) {
		checkGL(() ->
				glCopyNamedBufferSubData(transferBuffer.source().getID(), transferBuffer.destination().getID(), sourceOffset, destinationOffset, transferBuffer.source().getSize()),
				"[GLCommandBuffer]: Failed to copy buffer data"
		);
	}

	@Override
	public void bindPipeline(Pipeline pipeline, boolean clear) {
		pipeline.bindPipeline(clear);
	}


	@Override
	public void updateViewport(Pipeline pipeline, RenderPassAttachments attachments, MemoryStack stack) {
		glViewport(0, 0, attachments.getWidth(), attachments.getHeight());
	}

	@Override
	public GLCommandBuffer setName(String name) {
		return this;
	}
}
