package net.ice.curio.graphics.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.heirloom.color.RGBColor;
import org.lwjgl.system.MemoryStack;
import org.tinylog.Logger;

public abstract class Attachment {

	//TODO: implement
	protected int currentStage;
	protected int currentAccess;
	protected int currentImageLayout;

	protected boolean isDepthAttachment;
	protected final int width;
	protected final int height;
	protected final int layers;
	protected final Texture.Format format;
	protected final RGBColor clearColor;
	protected final GraphicsContext context;

	protected Texture texture;

	public Attachment(GraphicsContext context, int width, int height, int layers, Texture.Format format, boolean isDepthAttachment, RGBColor clearColor, boolean deferTexture) {
		Logger.debug("Creating {} attachment @ {}x{} ({})", format, width, height, layers);

		this.context = context;
		this.width = width;
		this.height = height;
		this.layers = layers;
		this.format = format;
		this.isDepthAttachment = isDepthAttachment;

		if(!deferTexture) {
			this.texture = createAttachmentTexture(width, height, layers, format);
		}

		this.clearColor = clearColor;
	}

	public Attachment(GraphicsContext context, int width, int height, int layers, Texture.Format format, boolean isDepthAttachment, RGBColor clearColor) {
		this(context, width, height, layers, format, isDepthAttachment, clearColor, false);
	}

	public void destroy() {
		texture.cleanup();
		cleanup();
	}

	@Deprecated
	protected abstract void imageBarrier(CommandBuffer commandBuffer);

	protected abstract Texture createAttachmentTexture(int width, int height, int layers, Texture.Format format);
	public abstract Attachment recreate(int newWidth, int newHeight);
	protected abstract void cleanup();

	public Texture getTexture() {
		return texture;
	}

	public Texture.Format getFormat() {
		return format;
	}

	public RGBColor getClearColor() {
		return clearColor;
	}
}
