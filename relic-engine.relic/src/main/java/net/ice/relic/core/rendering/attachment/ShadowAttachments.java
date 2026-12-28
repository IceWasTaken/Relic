package net.ice.relic.core.rendering.attachment;

import net.ice.curio.graphics.RenderPassAttachments;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.Attachment;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.heirloom.color.RGBColor;

public final class ShadowAttachments extends RenderPassAttachments {

	public static final int SIZE = 4096;
	public static final int LAYER_COUNT = 3;

	private final Attachment shadowAttachment;
	private final Attachment depthAttachment;

	public ShadowAttachments(GraphicsContext context) {
		super(context, SIZE, SIZE);

		this.shadowAttachment = createColorAttachment(LAYER_COUNT, new RGBColor(255, 255, 0, 0));
		this.depthAttachment = createDepthAttachment(LAYER_COUNT, new RGBColor(0, 0, 0, 0));
	}


	@Override
	public Texture.Format getColorFormat() {
		return Texture.Format.RGBA16F;
	}

	@Override
	public Texture.Format getDepthFormat() {
		return Texture.Format.D32F;
	}
}
