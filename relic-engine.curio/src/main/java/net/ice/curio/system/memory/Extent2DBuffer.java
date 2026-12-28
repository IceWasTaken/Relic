package net.ice.curio.system.memory;

import net.ice.heirloom.math.Extent2D;

public class Extent2DBuffer extends Buffer<Extent2D> {

	public Extent2DBuffer() {
		super(2 * Integer.BYTES);
	}

	@Override
	protected Extent2D readNew() {
		return new Extent2D(buffer.getInt(), buffer.getInt());
	}

	@Override
	protected Extent2D readInto(Extent2D existing) {
		return existing.set(buffer.getInt(), buffer.getInt());
	}
}
