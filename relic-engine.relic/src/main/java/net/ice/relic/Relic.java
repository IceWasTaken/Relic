package net.ice.relic;

import net.ice.heirloom.Version;
import net.ice.relic.core.EngineState;
import net.ice.relic.core.cache.MaterialCache;
import net.ice.relic.core.cache.ModelCache;
import net.ice.relic.core.cache.TextureCache;
import net.ice.relic.core.particle.ParticleSystem;
import net.ice.relic.core.scene.Scene;

public final class Relic {

	private static final Version RELIC_VERSION = new Version(0, 7, 0);

	//private final RelicApplication relicApplication;

	private Scene currentScene;
	private ModelCache modelCache;
	private EngineState currentState;
	private TextureCache textureCache;
	private MaterialCache materialCache;
	private ParticleSystem particleSystem;

//	private final Timer timer;
//	private final RegistrationManager registrationManager;
//	private final Curio curio;
//	private final AbstractRenderer renderer;

	public Relic() {

	}

	public static Version getVersion() {
		return RELIC_VERSION;
	}
}
