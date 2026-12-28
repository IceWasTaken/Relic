package net.ice.curio.graphics.object.pipeline.state;

//based on VkPipelineRasterizationStateCreateInfo
public class RasterizationState {

	public enum CullMode {
		NONE,
		FRONT,
		BACK,
		FRONT_AND_BACK
	}

	public enum PolygonMode {
		FILL,
		LINE,
		POINT
	}

	public enum FrontFace {
		COUNTER_CLOCKWISE,
		CLOCKWISE
	}

	public static final RasterizationState DEFAULT = new RasterizationState();

	private PolygonMode polygonMode = PolygonMode.FILL;
	private FrontFace frontFace = FrontFace.COUNTER_CLOCKWISE;
	private CullMode cullMode = CullMode.BACK;
	private boolean clampDepth = true;
	private float lineWidth = 1.0f;

	public RasterizationState() {}

	public RasterizationState polygonMode(PolygonMode polygonMode) {
		this.polygonMode = polygonMode;
		return this;
	}

	public RasterizationState frontFace(FrontFace frontFace) {
		this.frontFace = frontFace;
		return this;
	}

	public RasterizationState cullMode(CullMode cullMode) {
		this.cullMode = cullMode;
		return this;
	}

	public RasterizationState clampDepth(boolean clampDepth) {
		this.clampDepth = clampDepth;
		return this;
	}

	public RasterizationState lineWidth(float lineWidth) {
		this.lineWidth = lineWidth;
		return this;
	}

	public PolygonMode polygonMode() {
		return polygonMode;
	}

	public FrontFace frontFace() {
		return frontFace;
	}

	public CullMode cullMode() {
		return cullMode;
	}

	public boolean clampDepth() {
		return clampDepth;
	}

	public float lineWidth() {
		return lineWidth;
	}

	public record Struct(int polygonMode, int frontFace, int cullMode, boolean clampDepth, float lineWidth) {}
}
