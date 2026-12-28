package net.ice.curio.graphics.object;

import net.ice.curio.graphics.GraphicsContext;

import static net.ice.curio.graphics.object.Samplers.SamplerFormat.*;
import static net.ice.curio.graphics.object.Samplers.SamplerOption.*;

public abstract class Samplers {

	public final Sampler SAMPLER_UI;
	public final Sampler SAMPLER_UI_CLAMPED;
	public final Sampler SAMPLER_BILINEAR_FILTERING;
	public final Sampler SAMPLER_TRILINEAR_FILTERING;
	public final Sampler SAMPLER_RETRO;

	protected abstract Sampler createSampler(GraphicsContext context, SamplerFormat format);

	public Samplers(GraphicsContext context) {
		this.SAMPLER_UI = createSampler(context, UI);
		this.SAMPLER_UI_CLAMPED = createSampler(context, UI_CLAMPED);
		this.SAMPLER_BILINEAR_FILTERING = createSampler(context, BILINEAR_FILTERING);
		this.SAMPLER_TRILINEAR_FILTERING = createSampler(context, TRILINEAR_FILTERING);
		this.SAMPLER_RETRO = createSampler(context, RETRO);
	}

	public abstract static class Sampler {
		private final GraphicsContext context;

		protected Sampler(GraphicsContext context) {
			this.context = context;
		}

		public abstract long getHandle();
	}

	public enum SamplerOption {
		REPEAT,
		LINEAR,
		NEAREST,
		CLAMP_TO_EDGE,
		LINEAR_MIPMAP_LINEAR,
		NEAREST_MIPMAP_LINEAR,
	}

	public enum SamplerFormat {
		UI(REPEAT, REPEAT, REPEAT, NEAREST, NEAREST, 16.0f),
		UI_CLAMPED(CLAMP_TO_EDGE, CLAMP_TO_EDGE, CLAMP_TO_EDGE, NEAREST, NEAREST, 1.0f),
		BILINEAR_FILTERING(REPEAT, REPEAT, REPEAT, LINEAR, LINEAR, 16.0f),
		TRILINEAR_FILTERING(REPEAT, REPEAT, REPEAT, LINEAR_MIPMAP_LINEAR, LINEAR, 16.0f),
		RETRO(REPEAT, REPEAT, REPEAT, NEAREST_MIPMAP_LINEAR, NEAREST, 1.0f);

		public final SamplerOption wrapS;
		public final SamplerOption wrapT;
		public final SamplerOption wrapR;
		public final SamplerOption minFilter;
		public final SamplerOption magFilter;
		public final float anisotropicFactor;

		SamplerFormat(
				SamplerOption wrapS,
				SamplerOption wrapT,
				SamplerOption wrapR,
				SamplerOption minFilter,
				SamplerOption magFilter,
				float anisotropicFactor
		) {
			this.wrapS = wrapS;
			this.wrapT = wrapT;
			this.wrapR = wrapR;
			this.minFilter = minFilter;
			this.magFilter = magFilter;
			this.anisotropicFactor = anisotropicFactor;
		}
	}
	

}
