package net.ice.heirloom.math;

public class Extent2D {

	private int width;
	private int height;

	public Extent2D(int width, int height) {
		this.width = width;
		this.height = height;
	}

	public Extent2D(int size) {
		this(size, size);
	}

	public Extent2D() {
		this(0, 0);
	}

	public Extent2D set(int width, int height) {
		this.width = width;
		this.height = height;

		return this;
	}

	public int width() {
		return width;
	}

	public int height() {
		return height;
	}
}
