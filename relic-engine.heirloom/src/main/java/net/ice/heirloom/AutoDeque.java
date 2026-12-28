package net.ice.heirloom;

import java.util.ArrayDeque;

public class AutoDeque<T> extends ArrayDeque<T> {

	private final int maxCapacity;

	public AutoDeque(int maxCapacity) {
		super(maxCapacity);
		this.maxCapacity = maxCapacity;
	}

	@Override
	public void addFirst(T t) {
		if(size() >= maxCapacity) {
			removeLast();
		}
		super.addFirst(t);
	}

	@Override
	public void addLast(T t) {
		if(size() >= maxCapacity) {
			removeFirst();
		}
		super.addLast(t);
	}

	@Override
	public boolean offerFirst(T t) {
		addLast(t);
		return true;
	}
}
