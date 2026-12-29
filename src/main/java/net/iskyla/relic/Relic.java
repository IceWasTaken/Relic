package net.iskyla.relic;

import net.iskyla.heirloom.Version;
import net.iskyla.relic.core.EngineState;
import net.iskyla.relic.core.cache.MaterialCache;
import net.iskyla.relic.core.cache.ModelCache;
import net.iskyla.relic.core.cache.TextureCache;
import net.iskyla.relic.core.particle.ParticleSystem;
import net.iskyla.relic.core.scene.Scene;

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
