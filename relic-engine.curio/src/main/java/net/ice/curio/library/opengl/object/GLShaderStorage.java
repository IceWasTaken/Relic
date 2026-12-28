package net.ice.curio.library.opengl.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.Storage;
import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.graphics.object.Samplers;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.opengl.object.texture.GLTexture2D;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.lwjgl.opengl.ARBDirectStateAccess.glBindTextureUnit;

public class GLShaderStorage extends Storage {

	private Buffer buffer;
	private List<Texture> textures;

	public GLShaderStorage(GraphicsContext context, StorageLayout layout) {
		super(context, layout);
	}

	@Override
	public void setBuffer(Buffer buffer, long size, StorageLayout.Layout layout) {
		this.buffer = buffer;
	}

	@Override
	public void setImageAttachments(List<Texture> images, Samplers.Sampler sampler, int binding) {
		this.textures = images;
	}

	@Override
	public void setImageAttachment(Texture image, Samplers.Sampler sampler, int binding) {
		textures = new ArrayList<>();
		textures.add(image);
	}

	@Override
	public void setImages(List<Texture> images, Samplers.Sampler sampler, int binding) {
		if(buffer != null) {
			buffer.cleanup();
			buffer = null;
		}

		if(images.isEmpty()) {
			return;
		}

		buffer = Buffer.BufferAllocator.createBuffer(context)
				.hostVisible()
				.memoryUsageAuto()
				.sequentialWrite()
				.storageBuffer()
				.debugName("TEXTURE_BUFFER_FUCKFUCK")
				.allocate(images.size() * 8L);

		buffer.map(0);
		int index = 0;
		for(Texture tex : images) {
			GLTexture2D texture = (GLTexture2D) tex;

			if(texture.getHandle() == 0) {
				texture.generateBindless(sampler);
			}

			buffer.putLong(index * 8, texture.getHandle());
			index++;
		}
		buffer.flip();
		buffer.unmap();
	}

	@Override
	public long getHandle() {
		if(buffer != null){
			return buffer.getID();
		}

		if(textures != null) {
			int i = 0;
			for(Texture texture : textures) {
				glBindTextureUnit(i, texture.getID());
				i++;
			}
			return 0;
		}

		Logger.warn("[GLShaderStorage]: Attempted to retrieve handle without any buffer attached");
		return 0;
	}
}
