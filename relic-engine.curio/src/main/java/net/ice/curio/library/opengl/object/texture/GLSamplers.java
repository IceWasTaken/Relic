package net.ice.curio.library.opengl.object.texture;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.Samplers;

import static org.lwjgl.opengl.ARBTextureFilterAnisotropic.GL_TEXTURE_MAX_ANISOTROPY;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE;
import static org.lwjgl.opengl.GL12.GL_TEXTURE_WRAP_R;
import static org.lwjgl.opengl.GL33.glSamplerParameterf;
import static org.lwjgl.opengl.GL33.glSamplerParameteri;
import static org.lwjgl.opengl.ARBDirectStateAccess.*;

public class GLSamplers extends Samplers {

	public GLSamplers(GraphicsContext context) {
		super(context);
	}

	@Override
	protected Sampler createSampler(GraphicsContext context, Samplers.SamplerFormat format) {
		return new GLSampler(context, format);
	}

	public static class GLSampler extends Samplers.Sampler {
		private final int handle;

		private GLSampler(GraphicsContext context, SamplerFormat samplerFormat) {
			super(context);

			this.handle = glCreateSamplers();

			glSamplerParameteri(handle, GL_TEXTURE_MIN_FILTER, getSamplerOption(samplerFormat.minFilter));
			glSamplerParameteri(handle, GL_TEXTURE_MAG_FILTER, getSamplerOption(samplerFormat.magFilter));
			glSamplerParameteri(handle, GL_TEXTURE_WRAP_S, getSamplerOption(samplerFormat.wrapS));
			glSamplerParameteri(handle, GL_TEXTURE_WRAP_T, getSamplerOption(samplerFormat.wrapT));
			glSamplerParameteri(handle, GL_TEXTURE_WRAP_R, getSamplerOption(samplerFormat.wrapR));
			glSamplerParameterf(handle, GL_TEXTURE_MAX_ANISOTROPY, samplerFormat.anisotropicFactor);
		}

		@Override
		public long getHandle() {
			return handle;
		}

		private int getSamplerOption(SamplerOption samplerOption) {
			return switch(samplerOption) {
				case REPEAT -> GL_REPEAT;
				case LINEAR -> GL_LINEAR;
				case NEAREST -> GL_NEAREST;
				case CLAMP_TO_EDGE -> GL_CLAMP_TO_EDGE;
				case LINEAR_MIPMAP_LINEAR -> GL_LINEAR_MIPMAP_LINEAR;
				case NEAREST_MIPMAP_LINEAR -> GL_NEAREST_MIPMAP_LINEAR;
			};
		}
	}


}
