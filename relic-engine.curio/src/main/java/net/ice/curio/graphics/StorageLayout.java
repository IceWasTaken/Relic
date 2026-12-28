package net.ice.curio.graphics;

public abstract class StorageLayout {

	private final Layout[] layouts;

	public StorageLayout(Layout... layouts) {
		this.layouts = layouts;
	}

	public Layout[] getLayouts() {
		return layouts;
	}

	public record Layout(Type type, int binding, int count, int stage) {

		public static Layout[] of(Layout... layouts) {
			return layouts;
		}

	}


	public enum Type {
		COMBINED_SAMPLER_BOUND, //glBindTextureUnit
		COMBINED_SAMPLER, //uint64_t
		UNIFORM_BUFFER,
		STORAGE_BUFFER
	}
}
