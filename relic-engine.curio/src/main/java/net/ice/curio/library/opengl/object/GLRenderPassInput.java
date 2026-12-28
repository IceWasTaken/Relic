package net.ice.curio.library.opengl.object;

import net.ice.curio.graphics.RenderPassInput;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.library.opengl.OpenGLContext;

import static org.lwjgl.opengl.ARBDirectStateAccess.*;
import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL30C.glBindVertexArray;

public class GLRenderPassInput extends RenderPassInput {

	private final int vertexArrayObject;
	private final int vertexStride;

	public GLRenderPassInput(OpenGLContext context, VertexInput vertexInput) {
		super(context, vertexInput);

		this.vertexArrayObject = glCreateVertexArrays();

		int i = 0;
		int stride = 0;
		for(VertexInput.AttributeFormat format : vertexInput.formats()){
			glEnableVertexArrayAttrib(vertexArrayObject, i);
			glVertexArrayAttribFormat(vertexArrayObject, i, getCount(format.type()), getInputType(format.type()), format.normalized(), stride);
			glVertexArrayAttribBinding(vertexArrayObject, i, 0);

			stride = stride + sizeOf(format.type()) * getCount(format.type());

			i++;
		}

		this.vertexStride = stride;
	}

	@Override
	public void bind(
			CommandBuffer commandBuffer,
			Buffer[] vertexBuffers,
			Buffer indexBuffer,
			boolean useShort
	) {
		setVertexBuffer(vertexBuffers);
		setIndexBuffer(indexBuffer);
		glBindVertexArray(vertexArrayObject);
	}

	@Override
	public void setVertexBuffer(Buffer[] vertexBuffer) {
		glVertexArrayVertexBuffer(vertexArrayObject, 0, vertexBuffer[0].getID(), 0, vertexStride);
		super.setVertexBuffer(vertexBuffer);
	}

	@Override
	public void setIndexBuffer(Buffer indexBuffer) {
		glVertexArrayElementBuffer(vertexArrayObject, indexBuffer.getID());
		super.setIndexBuffer(indexBuffer);
	}

	private int sizeOf(InputType type) {
		return switch (type) {
			case RGBA -> 1;
			case RGB -> 1;
			case RG -> 1;
			case R -> 1;
			case VEC4 -> 4; //float
			case VEC3 -> 4;
			case VEC2 -> 4;
		};
	}

	private int getInputType(InputType type) {
		return switch (type) {
			case RGBA -> GL_UNSIGNED_BYTE;
			case RGB -> GL_UNSIGNED_BYTE;
			case RG -> GL_UNSIGNED_BYTE;
			case R -> GL_UNSIGNED_BYTE;
			case VEC4 -> GL_FLOAT;
			case VEC3 -> GL_FLOAT;
			case VEC2 -> GL_FLOAT;
		};
	}

	private int getCount(InputType type) {
		return switch(type) {
			case RGBA -> 4;
			case RGB -> 3;
			case RG -> 2;
			case R -> 1;
			case VEC4 -> 4;
			case VEC3 -> 3;
			case VEC2 -> 2;
		};
	}

}
