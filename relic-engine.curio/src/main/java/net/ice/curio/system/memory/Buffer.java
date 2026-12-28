package net.ice.curio.system.memory;

import org.lwjgl.system.Checks;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

abstract class Buffer<T> implements AutoCloseable {

	protected final ByteBuffer buffer;

	protected abstract T readNew();
	protected abstract T readInto(T existing);

	public Buffer(int size) {
		this.buffer = MemoryUtil.memAlloc(size).order(ByteOrder.nativeOrder());
	}

	public T get() {
		buffer.position(0);
		return readNew();
	}

	public T get(T existing) {
		buffer.position(0);
		return readInto(existing);
	}

	public void putInt(int pos, int val) {
		buffer.putInt(pos, val);
	}

	public void putFloat(int pos, float val) {
		buffer.putFloat(pos, val);
	}

	public void putLong(int pos, long val) {
		buffer.putLong(pos, val);
	}

	public void putShort(int pos, short val) {
		buffer.putShort(pos, val);
	}

	public void putDouble(int pos, double val) {
		buffer.putDouble(pos, val);
	}

	public void putBoolean(int pos, boolean val) {
		buffer.putInt(pos, val ? 1 : 0);
	}

	public void checkSafe(int size) {
		Checks.checkSafe(buffer, size);
	}

	public long memAddress(int offset) {
		return buffer == null ? 0L : MemoryUtil.memAddress(buffer, offset);
	}

	public long memAddress() {
		return MemoryUtil.memAddressSafe(buffer);
	}

	//etc

	@Override
	public void close() {
		MemoryUtil.memFree(buffer);
	}
}
