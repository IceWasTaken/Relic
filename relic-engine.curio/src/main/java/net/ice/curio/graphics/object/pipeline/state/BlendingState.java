package net.ice.curio.graphics.object.pipeline.state;

//VkPipelineColorBlendAttachmentState
public class BlendingState {

	public enum BlendingFactor {

		ZERO,
		ONE,

		SOURCE_COLOR,
		ONE_MINUS_SOURCE_COLOR,
		DESTINATION_COLOR,
		ONE_MINUS_DESTINATION_COLOR,

		SOURCE_ALPHA,
		ONE_MINUS_SOURCE_ALPHA,
		DESTINATION_ALPHA,
		ONE_MINUS_DESTINATION_ALPHA,

		CONSTANT_COLOR,
		ONE_MINUS_CONSTANT_COLOR,

		CONSTANT_ALPHA,
		ONE_MINUS_CONSTANT_ALPHA,

	}

	public enum BlendingEquation {

		ADD,
		SUBTRACT,
		REVERSE_SUBTRACT,
		MIN,
		MAX

	}

	public static final BlendingState DEFAULT = new BlendingState();


	private boolean blend = false;

	private BlendingEquation colorBlendingEquation = BlendingEquation.ADD;
	private BlendingEquation alphaBlendingEquation = BlendingEquation.ADD;

	private BlendingFactor sourceColorBlendingFactor = BlendingFactor.ONE;
	private BlendingFactor destinationColorBlendingFactor = BlendingFactor.ZERO;

	private BlendingFactor sourceAlphaBlendingFactor = BlendingFactor.ONE;
	private BlendingFactor destinationAlphaBlendingFactor = BlendingFactor.ZERO;

	public BlendingState() {}

	public BlendingState blend(boolean blend) {
		this.blend = blend;
		return this;
	}

	public BlendingState colorBlendingEquation(BlendingEquation colorBlendingEquation) {
		this.colorBlendingEquation = colorBlendingEquation;
		return this;
	}

	public BlendingState alphaBlendingEquation(BlendingEquation alphaBlendingEquation) {
		this.alphaBlendingEquation = alphaBlendingEquation;
		return this;
	}

	public BlendingState blendingEquation(BlendingEquation blendingEquation) {
		this.alphaBlendingEquation = blendingEquation;
		this.colorBlendingEquation = blendingEquation;
		return this;
	}

	public BlendingState sourceColorBlendingFactor(BlendingFactor sourceColorBlendingFactor) {
		this.sourceColorBlendingFactor = sourceColorBlendingFactor;
		return this;
	}

	public BlendingState destinationColorBlendingFactor(BlendingFactor destinationColorBlendingFactor) {
		this.destinationColorBlendingFactor = destinationColorBlendingFactor;
		return this;
	}

	public BlendingState sourceAlphaBlendingFactor(BlendingFactor sourceAlphaBlendingFactor) {
		this.sourceAlphaBlendingFactor = sourceAlphaBlendingFactor;
		return this;
	}

	public BlendingState destinationAlphaBlendingFactor(BlendingFactor destinationAlphaBlendingFactor) {
		this.destinationAlphaBlendingFactor = destinationAlphaBlendingFactor;
		return this;
	}

	public BlendingState blendingFactor(BlendingFactor source,  BlendingFactor destination) {
		this.sourceColorBlendingFactor = source;
		this.destinationColorBlendingFactor = destination;
		this.sourceAlphaBlendingFactor = source;
		this.destinationAlphaBlendingFactor = destination;
		return this;
	}

	public boolean blend() {
		return blend;
	}

	public BlendingEquation colorBlendingEquation() {
		return colorBlendingEquation;
	}

	public BlendingEquation alphaBlendingEquation() {
		return alphaBlendingEquation;
	}

	public BlendingFactor sourceColorBlendingFactor() {
		return sourceColorBlendingFactor;
	}

	public BlendingFactor destinationColorBlendingFactor() {
		return destinationColorBlendingFactor;
	}

	public BlendingFactor sourceAlphaBlendingFactor() {
		return sourceAlphaBlendingFactor;
	}

	public BlendingFactor destinationAlphaBlendingFactor() {
		return destinationAlphaBlendingFactor;
	}

	public record Struct(
			boolean enableBlending,

			int colorBlendingEquation,
			int alphaBlendingEquation,

			int sourceColorBlendingFactor,
			int destinationColorBlendingFactor,

			int sourceAlphaBlendingFactor,
			int destinationAlphaBlendingFactor
	){}





}
