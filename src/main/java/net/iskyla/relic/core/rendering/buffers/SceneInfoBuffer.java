package net.iskyla.relic.core.rendering.buffers;

import net.iskyla.curio.graphics.GraphicsContext;
import net.iskyla.curio.graphics.memory.Struct;
import net.iskyla.curio.graphics.memory.StructType;
import net.iskyla.curio.graphics.object.resource.Buffer;
import net.iskyla.relic.core.scene.Scene;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class SceneInfoBuffer {

	private final Struct sceneInfoStruct;

	private Buffer[] sceneInfoBuffer;

	public SceneInfoBuffer() {
		this.sceneInfoStruct = new Struct(StructType.STD430) {
			@Override
			public Class<?> getRecord() {
				return SceneInfoStruct.class;
			}
		};
	}

	public void init(GraphicsContext context) {
		this.sceneInfoBuffer = Buffer.BufferAllocator.createBuffer(context)
				.storageBuffer()
				.preferDeviceMemory()
				.sequentialWrite()
				.hostVisible()
				.debugName("SCENE_INFO_BUFFER")
				.allocate(sceneInfoStruct.getStride(), 2);
	}

	public void update(Scene scene, int frameIndex) {
		sceneInfoBuffer[frameIndex].map(0);

		sceneInfoBuffer[frameIndex].putMatrix4f(sceneInfoStruct.getOffset(0), scene.getMatrix().getProjMatrix());
		sceneInfoBuffer[frameIndex].putMatrix4f(sceneInfoStruct.getOffset(1), scene.getCamera().getViewMatrix());
		sceneInfoBuffer[frameIndex].putVec3f(sceneInfoStruct.getOffset(2), scene.getCamera().getPosition());
		sceneInfoBuffer[frameIndex].putInt(sceneInfoStruct.getOffset(3), scene.getLightCount());
		sceneInfoBuffer[frameIndex].putVec3f(sceneInfoStruct.getOffset(4), scene.getAmbientLight().getColor().div().vec3f());
		sceneInfoBuffer[frameIndex].putFloat(sceneInfoStruct.getOffset(5), scene.getAmbientLight().getIntensity());

		sceneInfoBuffer[frameIndex].unmap();
	}

	public Buffer[] getSceneInfoBuffer() {
		return sceneInfoBuffer;
	}

	record SceneInfoStruct(
			Matrix4f projectionMatrix,
			Matrix4f viewMatrix,

			Vector3f cameraPos,
			int lightCount,
			Vector3f ambientLightColor,
			float ambientLightStrength
	) {}


}
