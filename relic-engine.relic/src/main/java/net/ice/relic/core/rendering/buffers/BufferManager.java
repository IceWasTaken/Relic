package net.ice.relic.core.rendering.buffers;

import net.ice.curio.graphics.CommandPool;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.Queue;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.relic.RelicApplication;
import net.ice.relic.core.ecs.component.components.rendering.ModelComponent;
import net.ice.relic.core.ecs.entity.Entity;
import net.ice.relic.core.model.mesh.Mesh;
import net.ice.relic.core.model.mesh.MeshData;
import net.ice.relic.core.model.Model;
import org.tinylog.Logger;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class BufferManager {

	public static boolean SHOULD_UPDATE_BUFFERS = false;

	private final InstanceBuffer instanceBuffer;
	private final DrawCommandBuffer staticCommandBuffer;
	private final DrawCommandBuffer animatedCommandBuffer;
	private final SceneInfoBuffer sceneInfoBuffer;
	private final MeshBuffer meshBuffer;

	private static final Deque<Entity> entityLoadingQueue = new ArrayDeque<>();

	private final Set<Model> loadedModels = new LinkedHashSet<>();
	private final Map<Model, BufferedModel> loadedModelInfos = new HashMap<>();

	RelicApplication application;

	private final GraphicsContext context;

	public BufferManager(GraphicsContext context, RelicApplication application) {
		this.context = context;
		this.application = application;
		this.instanceBuffer = new InstanceBuffer(this);
		this.staticCommandBuffer = new DrawCommandBuffer();
		this.animatedCommandBuffer = new DrawCommandBuffer();
		this.sceneInfoBuffer = new SceneInfoBuffer();
		this.meshBuffer = new MeshBuffer(context);
	}

	public void init() {
		instanceBuffer.init(context);
		staticCommandBuffer.init(context);
		animatedCommandBuffer.init(context);
		sceneInfoBuffer.init(context);
		meshBuffer.init(context);
	}

	public void update(CommandPool commandPool, Queue queue, int frame) {
		if(!entityLoadingQueue.isEmpty()) {
			Entity entity = entityLoadingQueue.pollFirst();
			long start = System.nanoTime();

			ModelComponent modelComponent = entity.getComponent(ModelComponent.class);
			if(modelComponent != null) {
				Model model = modelComponent.getModel();
				if (!loadedModels.contains(model)) {
					loadedModelInfos.put(model, loadModel(model));
				}
				loadedModelInfos.get(model).newInstance();
				SHOULD_UPDATE_BUFFERS = true;
			} else {
				return;
			}

			long time = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
			if(time <= 0) {
				Logger.debug("Entity '{}' took <{}ms to load", entity.getName(), time);
			} else {
				Logger.debug("Entity '{}' took {}ms to load", entity.getName(), time);
			}
		}

		sceneInfoBuffer.update(application.getCurrentScene(), frame);

		if(SHOULD_UPDATE_BUFFERS) {
			instanceBuffer.updateSources(application.getMaterialCache(), application.getTextureCache());
			staticCommandBuffer.updateSources(frame);

			SHOULD_UPDATE_BUFFERS = false;
		}

		meshBuffer.update(commandPool, queue, frame);
		staticCommandBuffer.update(commandPool, queue, frame);
		instanceBuffer.update(commandPool, queue, frame);
	}

	private BufferedModel loadModel(Model model) {
		List<MeshData> meshes = model.getMeshData();
		List<Mesh> bufferedMeshes = new ArrayList<>();

		for (MeshData mesh : meshes) {
			bufferedMeshes.add(meshBuffer.loadMesh(mesh, model.isAnimated()));
		}

		loadedModels.add(model);

		return new BufferedModel(staticCommandBuffer, bufferedMeshes);
	}

	public void loadEntity(Entity entity) {
		entityLoadingQueue.add(entity);
	}

	public DrawCommandBuffer getStaticCommandBuffer() {
		return staticCommandBuffer;
	}

	public MeshBuffer getMeshBuffer() {
		return meshBuffer;
	}

	public InstanceBuffer getInstanceBuffer() {
		return instanceBuffer;
	}

	public SceneInfoBuffer getSceneInfoBuffer() {
		return sceneInfoBuffer;
	}



	public Set<Model> getLoadedModels() {
		return loadedModels;
	}

	public static class BufferedModel {
		private final List<DrawCommandBuffer.DrawCommand> drawCommands;

		public BufferedModel(DrawCommandBuffer commandBuffer, List<Mesh> meshes) {
			this.drawCommands = new ArrayList<>();


			for (Mesh meshInfo : meshes) {
				drawCommands.add(new DrawCommandBuffer.DrawCommand(commandBuffer, meshInfo));
			}
		}

		public void newInstance() {
			for(DrawCommandBuffer.DrawCommand drawCommand : drawCommands) {
				drawCommand.newInstance();
			}
		}
	}


}
