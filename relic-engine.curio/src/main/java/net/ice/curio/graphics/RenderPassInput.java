package net.ice.curio.graphics;

import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.resource.Buffer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

import java.util.ArrayList;
import java.util.List;

public abstract class RenderPassInput {

	protected Buffer[] vertexBuffers;
	protected Buffer indexBuffer;

	protected final GraphicsContext context;

	public RenderPassInput(GraphicsContext context, VertexInput vertexInput) {
		this.context = context;
	}

	public abstract void bind(
			CommandBuffer commandBuffer,
			Buffer[] vertexBuffers,
			Buffer indexBuffer,
			boolean useShort
	);

	public void setVertexBuffer(Buffer[] vertexBuffer) {
		this.vertexBuffers = vertexBuffer;
	}

	public void setIndexBuffer(Buffer indexBuffer) {
		this.indexBuffer = indexBuffer;
	}

	public static class VertexInput {

		protected int attributeCount = 0;
		protected List<AttributeFormat> formats;

		public VertexInput() {
		}

		public VertexInput attributes(@Range(from = 0, to = 16) int attributeCount) {
			this.attributeCount = attributeCount;
			this.formats = new ArrayList<>(attributeCount);
			return this;
		}

		public VertexInput format(int index, AttributeFormat format) {
			formats.add(index, format);
			return this;
		}

		public VertexInput format(int index, InputType inputType, boolean normalized) {
			formats.add(index, new AttributeFormat(inputType, normalized));
			return this;
		}

		public List<AttributeFormat> formats() {
			return formats;
		}

		public int attributeCount() {
			return attributeCount;
		}

		public record AttributeFormat(InputType type, boolean normalized) {

			@Override
			public @NotNull String toString() {
				return "AttributeFormat: " + type + ", " + normalized;
			}
		}

	}

	public enum InputType {
		RGBA, //r8g8b8a8
		RGB,
		RG,
		R,
		VEC4,
		VEC3,
		VEC2,
	}
}