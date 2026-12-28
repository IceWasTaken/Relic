package net.ice.heirloom.map;

import java.util.*;

public class IndexedMap<K, V> extends LinkedHashMap<K, V> {

	private final List<K> indices = new ArrayList<>();

	public int indexOf(K key) {
		return indices.indexOf(key);
	}

	public V get(int i) {
		return super.get(indices.get(i));
	}

	@Override
	public V put(K key, V value) {
		if(!super.containsKey(key)) {
			indices.add(key);
		}

		return super.put(key, value);
	}
}
