package net.ice.curio.graphics;

import net.ice.curio.Curio;
import net.ice.curio.library.openxr.XRInstance;

public abstract class VRInstance {

	protected static VRInstance instance;

	protected Curio curio;

	public VRInstance(Curio curio) {
		this.curio = curio;
	}

	public abstract void init();
	public abstract void pollEvents();
	public abstract void destroy();

	public static VRInstance getInstance(Curio curio) {
		if(instance == null) {
			instance = new XRInstance(curio);
		}
		return instance;
	}
}
