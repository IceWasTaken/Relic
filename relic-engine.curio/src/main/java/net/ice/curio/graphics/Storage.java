package net.ice.curio.graphics;

import net.ice.curio.graphics.object.Samplers;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.object.resource.Texture;

import java.util.List;

//todo: FIX THIS ENTIRE FUCKING THING
public abstract class Storage {

	public StorageLayout storageLayout;
	protected GraphicsContext context;

	protected Storage(GraphicsContext context, StorageLayout layout) {
		this.context = context;
		this.storageLayout = layout;
	}

	public abstract long getHandle();
	public abstract void setBuffer(Buffer buffer, long size, StorageLayout.Layout layout);
	public abstract void setImageAttachments(List<Texture> images, Samplers.Sampler sampler, int binding);
	public abstract void setImageAttachment(Texture image, Samplers.Sampler sampler, int binding);

	public void setImageAttachment(long image, Samplers.Sampler sampler, int binding) {}

	public abstract void setImages(List<Texture> images, Samplers.Sampler sampler, int binding);
}
