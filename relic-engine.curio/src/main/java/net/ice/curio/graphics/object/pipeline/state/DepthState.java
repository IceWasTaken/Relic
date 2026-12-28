package net.ice.curio.graphics.object.pipeline.state;

//based on VkPipelineDepthStencilStateCreateInfo
public class DepthState {

	public enum CompareFunction {

		NEVER,
		LESS,
		EQUAL,
		LESS_OR_EQUAL,
		GREATER,
		NOT_EQUAL,
		GREATER_OR_EQUAL,
		ALWAYS

	}

	public static final DepthState DEFAULT = new DepthState();

	private boolean depthTest = true;
	private boolean depthWrite = true;
	private boolean depthBoundTest = false;
	private boolean stencilTest = false;
	private CompareFunction compareFunction = CompareFunction.GREATER;

	public DepthState() {}

	public DepthState depthTest(boolean enableDepthTest) {
		this.depthTest = enableDepthTest;
		return this;
	}

	public DepthState depthWrite(boolean enableDepthWrite) {
		this.depthWrite = enableDepthWrite;
		return this;
	}

	public DepthState depthBoundTest(boolean enableDepthBoundTest) {
		this.depthBoundTest = enableDepthBoundTest;
		return this;
	}

	public DepthState stencilTest(boolean enableStencilTest) {
		this.stencilTest = enableStencilTest;
		return this;
	}

	public DepthState compareFunction(CompareFunction compareFunction) {
		this.compareFunction = compareFunction;
		return this;
	}

	public boolean depthTest() {
		return depthTest;
	}

	public boolean depthWrite() {
		return depthWrite;
	}

	public boolean depthBoundTest() {
		return depthBoundTest;
	}

	public boolean stencilTest() {
		return stencilTest;
	}

	public CompareFunction compareFunction() {
		return compareFunction;
	}

	public record Struct(boolean depthTest, boolean depthWrite, boolean depthBoundTest, boolean stencilTest, int compareFunction){}
}
