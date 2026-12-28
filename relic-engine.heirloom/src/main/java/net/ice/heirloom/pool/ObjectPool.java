package net.ice.heirloom.pool;

import java.util.BitSet;
import java.util.Objects;
import java.util.function.Supplier;

//roughly based on ThreadLocal for creation
public class ObjectPool<T> {

	protected T[] pool;
	protected BitSet useTracker;
	private int lastPtr;

	public static <T> ObjectPool<T> newObjectPool(int size, Supplier<? extends T> supplier) {
		return new SuppliedObjectPool<>(size, supplier);
	}

	protected T initialValue() {
		return null;
	}

	//malloc, don't reset the object & just return whatever is there, even if it is filled with leftover data
	public ObjectLease<T> mLeaseObject() {
		findLease();

		useTracker.set(lastPtr, true);
		return new ObjectLease<>(this, lastPtr, pool[lastPtr]);
	}

	//calloc, reset the object to its initial value
	public ObjectLease<T> cLeaseObject() {
		findLease();

		useTracker.set(lastPtr, true);
		pool[lastPtr] = initialValue();
		return new ObjectLease<>(this, lastPtr, pool[lastPtr]);
	}

	public void releaseLease(ObjectLease<T> lease) {
		useTracker.set(lease.index, false);
	}

	private void findLease() {
		this.lastPtr = useTracker.nextClearBit(lastPtr);

		if(lastPtr >= pool.length) {
			//start check from 0
			this.lastPtr = useTracker.nextClearBit(0);

			if(lastPtr >= pool.length) {
				throw new IllegalStateException("ObjectPool exhausted (Potential memory leak!)");
			}
		}
	}

	static final class SuppliedObjectPool<T> extends ObjectPool<T> {

		private final Supplier<? extends T> supplier;

		SuppliedObjectPool(int size, Supplier<? extends T> supplier) {
			this.supplier = Objects.requireNonNull(supplier);
			this.pool = (T[]) new Object[size];
			this.useTracker = new BitSet(size);

			for (int i = 0; i < size; i++) {
				pool[i] = initialValue();
				useTracker.set(i, false);
			}
		}

		@Override
		protected T initialValue() {
			return supplier.get();
		}
	}

	public record ObjectLease<T>(ObjectPool<T> parent, int index, T object) implements AutoCloseable {

		public void set(T object) {
			parent.pool[index] = object;
		}

		@Override
		public void close() throws Exception {
			parent.releaseLease(this);
		}

	}
}
