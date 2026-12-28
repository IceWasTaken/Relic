package net.ice.curio.library.opengl.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.heirloom.color.RGBColor;

public class GLAttachment extends Attachment {

	private GLAttachment(GraphicsContext context, int width, int height, int layers, Texture.Format format, boolean isDepthAttachment, RGBColor clearColor) {
		super(context, width, height, layers, format, isDepthAttachment, clearColor);
	}

	public static GLAttachment newColorAttachment(GraphicsContext context, int width, int height, int layers, Texture.Format format, RGBColor clearColor) {
		return new GLAttachment(context, width, height, layers, format, false, clearColor);
	}

	public static GLAttachment newDepthAttachment(GraphicsContext context, int width, int height, int layers, Texture.Format format, RGBColor clearColor) {
		return new GLAttachment(context, width, height, layers, format, true, clearColor);
	}

	@Override
	protected void imageBarrier(CommandBuffer commandBuffer) {

	}

	@Override
	protected Texture createAttachmentTexture(int width, int height, int layers, Texture.Format format) {
		return context.createTexture(width, height, layers, format);
	}

	@Override
	public Attachment recreate(int newWidth, int newHeight) {
		destroy();
		return new GLAttachment(context, newWidth, newHeight, layers, format, isDepthAttachment, clearColor);
	}

	@Override
	protected void cleanup() {}
}
