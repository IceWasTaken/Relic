package net.iskyla.relic.client.test.scene;

import net.iskyla.curio.input.Input;
import net.iskyla.curio.input.enums.Key;
import net.iskyla.heirloom.io.resource.Resource;
import net.iskyla.relic.RelicApplication;
import net.iskyla.relic.client.test.gui.DebugGui;
import net.iskyla.relic.core.ecs.component.components.PhysicsComponent;
import net.iskyla.relic.core.ecs.component.components.TransformComponent;
import net.iskyla.relic.core.ecs.component.components.rendering.ModelComponent;
import net.iskyla.relic.core.ecs.component.components.rendering.ParticleEmitterComponent;
import net.iskyla.relic.core.ecs.entity.Entity;
import net.iskyla.relic.core.model.Model;
import net.iskyla.relic.core.physics.PhysicsWorld;
import net.iskyla.relic.common.io.ModelLoader;
import net.iskyla.relic.core.rendering.Renderer;
import net.iskyla.relic.core.scene.Scene;
import org.joml.Random;

import static org.lwjgl.assimp.Assimp.aiProcess_PreTransformVertices;

public class TestingScene extends Scene {

    public TestingScene(String name, RelicApplication application) {
        super(name, application);
    }

    private int lastCubeCount = 0;

    private boolean spawnCooldown = false;
    private Entity particleSource;

    @Override
    protected void sceneInit() {

        //Model scarabModel = getModelLoader().loadModel(Resource.getResource("relic", "assets/models/scarab/scarab.dae"), ModelLoader.DEFAULT_FLAGS | aiProcess_PreTransformVertices);
        Model sponzaModel = getModelLoader().loadModel(Resource.getResource("relic", "assets/models/sponza/Sponza.gltf"), ModelLoader.DEFAULT_FLAGS | aiProcess_PreTransformVertices);
        Model companionCube = getModelLoader().loadModel(Resource.getResourceFromString("relic:assets/models/CompanionCubes/EDITOR_companion_cube.obj"), ModelLoader.DEFAULT_FLAGS | aiProcess_PreTransformVertices);

//        Entity scarabEntity = createEntity("scarab");
//        scarabEntity.addComponent(new TransformComponent().setPosition(0, 0, 0));
//        scarabEntity.addComponent(new ModelComponent(scarabModel));
//        scarabModel.getEntities().add(scarabEntity);

        Entity sponzaEntity = createEntity("sponza");
        sponzaEntity.addComponent(new TransformComponent().setPosition(0, 0, 0));
        sponzaEntity.addComponent(new ModelComponent(sponzaModel));
        sponzaModel.getEntities().add(sponzaEntity);

        Entity sponzaEntity1 = createEntity("sponza1");
        sponzaEntity1.addComponent(new TransformComponent().setPosition(0, 0, 20));
        sponzaEntity1.addComponent(new ModelComponent(sponzaModel));
        sponzaModel.getEntities().add(sponzaEntity1);

        this.particleSource = createEntity("particleSource");
        particleSource.addComponent(new TransformComponent().setPosition(0, 5, 0));
        particleSource.addComponent(new ParticleEmitterComponent());

//        Entity cube = createEntity("cube");
//        cube.addComponent(new TransformComponent());
//        cube.addComponent(new ModelComponent(companionCube));
//        companionCube.getEntities().add(cube);

        //getLights().add(new Light(new Vector3f(1, -1, 2), false, 2, Colors.GRAY.getRGBColor()));
        setGUI(new DebugGui(application));

        camera.setPosition(-5, 3, 0);
        camera.setRotation((float) Math.toRadians(20.0f), (float) Math.toRadians(90));
    }

    @Override
    protected void sceneUpdate(float deltaTime) {
        if(Input.isKeyDown(Key.KEY_N) && !spawnCooldown) {
            Random random = new Random();

            Model companionCube = getApplication().getModelCache().getModel("EDITOR_companion_cube");

            Entity cube = createEntity("cube" + lastCubeCount);
            cube.addComponent(
                    new TransformComponent()
                            .setPosition(
                                    0, 25, 0
                            ).setScale(0.01f, 0.01f, 0.01f)
            );
            cube.addComponent(new ModelComponent(companionCube));
            cube.addComponent(new PhysicsComponent());
            companionCube.getEntities().add(cube);

            ((Renderer) getApplication().getRenderer()).getBufferManager().loadEntity(cube);

            lastCubeCount++;
            spawnCooldown = true;


        }
        if(Input.isKeyDown(Key.KEY_M)) {
            spawnCooldown = false;
        }

        PhysicsWorld.processPhysics(this, deltaTime);

        for(Entity entity : getEntities()) {
            ParticleEmitterComponent component;
            if((component = entity.getComponent(ParticleEmitterComponent.class)) != null) {
                component.update(entity, deltaTime);
            }
        }
    }

    @Override
    protected void sceneDestroy() {

    }

}
