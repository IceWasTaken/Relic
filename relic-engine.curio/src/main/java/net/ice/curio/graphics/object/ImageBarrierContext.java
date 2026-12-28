package net.ice.curio.graphics.object;

public class ImageBarrierContext {

	public static final int IMAGE_LAYOUT_UNDEFINED = 0;
	public static final int IMAGE_LAYOUT_COLOR_ATTACHMENT = 2;
	public static final int IMAGE_LAYOUT_DEPTH_ATTACHMENT = 3;
	public static final int IMAGE_LAYOUT_SHADER_READ_ONLY = 5;
	public static final int IMAGE_LAYOUT_PRESENT = 1000001002;

	public static final long STAGE_NONE = 0;
	public static final long STAGE_TOP_OF_PIPE = 1;
	public static final long STAGE_FRAGMENT_SHADER = 128;
	public static final long STAGE_EARLY_FRAGMENT_TESTS = 256;
	public static final long STAGE_LATE_FRAGMENT_TESTS = 512;
	public static final long STAGE_FRAGMENT_TESTS = STAGE_EARLY_FRAGMENT_TESTS | STAGE_LATE_FRAGMENT_TESTS;
	public static final long STAGE_COLOR_ATTACHMENT_OUTPUT = 1024;
	public static final long STAGE_BOTTOM_OF_PIPE = 8192;

	public static final long ACCESS_NONE = 0;
	public static final long ACCESS_SHADER_READ = 32;
	public static final long ACCESS_COLOR_ATTACHMENT_READ = 128;
	public static final long ACCESS_COLOR_ATTACHMENT_WRITE = 256;
	public static final long ACCESS_COLOR_ATTACHMENT_RW = ACCESS_COLOR_ATTACHMENT_READ | ACCESS_COLOR_ATTACHMENT_WRITE;
	public static final long ACCESS_DEPTH_ATTACHMENT_READ = 512;
	public static final long ACCESS_DEPTH_ATTACHMENT_WRITE = 1024;
	public static final long ACCESS_DEPTH_ATTACHMENT_RW = ACCESS_DEPTH_ATTACHMENT_READ | ACCESS_DEPTH_ATTACHMENT_WRITE;

	//public static final long

	private int oldLayout;
	private int newLayout;
	private long sourceStage;
	private long destinationStage;
	private long sourceAccess;
	private long destinationAccess;
	private boolean isDepth;

	public ImageBarrierContext oldLayout(int oldLayout) {
		this.oldLayout = oldLayout;
		return this;
	}

	public ImageBarrierContext newLayout(int newLayout) {
		this.newLayout = newLayout;
		return this;
	}

	public ImageBarrierContext sourceStage(long sourceStage) {
		this.sourceStage = sourceStage;
		return this;
	}

	public ImageBarrierContext destinationStage(long destinationStage) {
		this.destinationStage = destinationStage;
		return this;
	}

	public ImageBarrierContext sourceAccess(long sourceAccess) {
		this.sourceAccess = sourceAccess;
		return this;
	}

	public ImageBarrierContext destinationAccess(long destinationAccess) {
		this.destinationAccess = destinationAccess;
		return this;
	}

	public ImageBarrierContext isDepth(boolean isDepth) {
		this.isDepth = isDepth;
		return this;
	}

	public int oldLayout() {
		return oldLayout;
	}

	public int newLayout() {
		return newLayout;
	}

	public long sourceStage() {
		return sourceStage;
	}

	public long destinationStage() {
		return destinationStage;
	}

	public long sourceAccess() {
		return sourceAccess;
	}

	public long destinationAccess() {
		return destinationAccess;
	}

	public boolean isDepth() {
		return isDepth;
	}
}
