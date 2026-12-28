package net.ice.curio.graphics;

public interface NameableObject<T extends NameableObject<?>> {

	T setName(String name);
}
