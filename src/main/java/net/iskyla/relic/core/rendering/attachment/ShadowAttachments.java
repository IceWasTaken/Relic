package net.iskyla.relic.core.rendering.attachment;

import net.iskyla.curio.graphics.RenderPassAttachments;
import net.iskyla.curio.graphics.GraphicsContext;
import net.iskyla.curio.graphics.object.Attachment;
import net.iskyla.curio.graphics.object.resource.Texture;
import net.iskyla.heirloom.color.RGBColor;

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
