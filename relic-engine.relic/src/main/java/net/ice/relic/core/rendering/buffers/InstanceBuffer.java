package net.ice.relic.core.rendering.buffers;

import net.ice.curio.graphics.CommandPool;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.Storage;
import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.graphics.memory.Struct;
import net.ice.curio.graphics.memory.StructType;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.Queue;
import net.ice.curio.graphics.object.pipeline.Shader;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.vulkan.object.DescriptorSetLayout;
import net.ice.relic.core.cache.MaterialCache;
import net.ice.relic.core.cache.TextureCache;
import net.ice.relic.core.ecs.component.components.TransformComponent;
import net.ice.relic.core.ecs.entity.Entity;
import net.ice.relic.core.model.material.Material;
import net.ice.relic.core.model.material.MaterialColor;
import net.ice.relic.core.model.material.MaterialFactor;
import net.ice.relic.core.model.mesh.MeshData;
import net.ice.relic.core.model.Model;
import org.joml.Matrix4f;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.List;

public class InstanceBuffer {

	private static InstanceBuffer instance;

	private final BufferManager bufferManager;

	private Buffer instanceBuffer;
	private Buffer[] inFlightInstanceBuffer;
	private Struct instanceStruct;

	private Buffer materialBuffer;
	private Buffer[] inFlightMaterialBuffers;
	private Struct materialStruct;

	private Storage[] textureStorage;

	public InstanceBuffer(BufferManager bufferManager) {
		this.bufferManager = bufferManager;

		instance = this;
	}

	public static InstanceBuffer getInstance() {
		return instance;
	}

	public void init(GraphicsContext context) {
		this.materialStruct = new Material.MaterialStruct();
		this.instanceStruct = new InstanceStruct();
//		this.mapStruct = new MapStruct();

		this.textureStorage = context.storageAllocator.create(
				"TEXTURE_STORAGE",
				2,
				context.createStorageLayout(
				new StorageLayout.Layout(StorageLayout.Type.COMBINED_SAMPLER, 0, 1000, Shader.SHADER_STAGE_FRAGMENT))
		);

		Buffer.BufferAllocator hostBufferAllocator = Buffer.BufferAllocator.createBuffer(context)
				.transferSrcBuffer()
				.sequentialWrite()
				.hostVisible()
				.memoryUsageAuto();

		Buffer.BufferAllocator gpuBufferAllocator = Buffer.BufferAllocator.createBuffer(context)
				.transferDstBuffer()
				.storageBuffer()
				.preferDeviceMemory();

//		this.mapBuffer = hostBufferAllocator
//				.debugName("TEXTURE_BUFFER")
//				.allocate(mapStruct.getStride() * 100L);

		this.instanceBuffer = hostBufferAllocator
				.debugName("INSTANCE_BUFFER")
				.allocate(instanceStruct.getStride() * 100L);

		this.materialBuffer = hostBufferAllocator
				.debugName("MATERIAL_BUFFER")
				.allocate(materialStruct.getStride() * 100L);

		this.inFlightMaterialBuffers = gpuBufferAllocator
				.debugName("IN_FLIGHT_MATERIAL_BUFFER")
				.allocate(materialStruct.getStride() * 100L, 2);

		this.inFlightInstanceBuffer = gpuBufferAllocator
				.debugName("IN_FLIGHT_INSTANCE_BUFFER")
				.shaderDeviceAddressBuffer()
				.allocate(instanceStruct.getStride() * 100L, 2);
	}

	public void updateSources(MaterialCache materialCache, TextureCache textureCache) {
		GraphicsContext context = GraphicsContext.getInstance();
		Logger.info("Updating sources for instance/texture/material buffers");

		int materialsSize = materialCache.getMaterialsList().size() * materialStruct.getStride();
//		int mapsSize = materialCache.getMaterialsList().size() * mapStruct.getStride();
		int instanceSize = 0;

		for(Model model : bufferManager.getLoadedModels()) {
			for(MeshData mesh : model.getMeshData()) {
				for(Entity entity : model.getEntities()) {
					instanceSize++;
				}
			}
		}

		instanceSize *= instanceStruct.getStride();

		if(materialBuffer == null || materialsSize >= materialBuffer.getSize()) {
			Logger.info("Resizing material buffer");
			if(materialBuffer != null) {
				materialBuffer.cleanup();
			}

			materialBuffer = Buffer.BufferAllocator.createBuffer(context)
					.transferSrcBuffer()
					.sequentialWrite()
					.hostVisible()
					.memoryUsageAuto()
					.debugName("MATERIAL_BUFFER")
					.allocate(materialsSize * 2L);
		}

//		if(mapBuffer == null || mapsSize >= mapBuffer.getSize()) {
//			Logger.info("Resizing map buffer");
//			if(mapBuffer != null) {
//				mapBuffer.cleanup();
//			}
//
//			mapBuffer = Buffer.BufferAllocator.createBuffer(context)
//					.transferSrcBuffer()
//					.sequentialWrite()
//					.hostVisible()
//					.memoryUsageAuto()
//					.debugName("TEXTURE_BUFFER")
//					.allocate(materialsSize * 2L);
//		}

		if(instanceBuffer == null || instanceSize >= instanceBuffer.getSize()) {
			Logger.info("Resizing instance buffer");
			if(instanceBuffer != null) {
				instanceBuffer.cleanup();
			}

			instanceBuffer = Buffer.BufferAllocator.createBuffer(context)
					.transferSrcBuffer()
					.sequentialWrite()
					.hostVisible()
					.memoryUsageAuto()
					.debugName("INSTANCE_BUFFER")
					.allocate(instanceSize * 2L);
		}

		instanceBuffer.map(0);
		materialBuffer.map(0);
//		mapBuffer.map(0);

//		if(materialCache.isDirty()) {
//
//
//			for(Material material : materialCache.getMaterialsList()) {
//				int base = materialStruct.getStride() * material.getMaterialIndex();
//
//				materialBuffer.putVec4f(materialStruct.getOffset(0) + base, material.getColor(MaterialColor.DIFFUSE).div().vec4f());
//				materialBuffer.putVec4f(materialStruct.getOffset(1) + base, material.getColor(MaterialColor.SPECULAR).div().vec4f());
//				materialBuffer.putFloat(materialStruct.getOffset(2) + base, material.getFactor(MaterialFactor.REFLECTANCE));
//				materialBuffer.putFloat(materialStruct.getOffset(3) + base, material.getFactor(MaterialFactor.ROUGHNESS_FACTOR));
//				materialBuffer.putFloat(materialStruct.getOffset(4) + base, material.getFactor(MaterialFactor.METALLIC_FACTOR));
//				materialBuffer.putInt(materialStruct.getOffset(5) + base, material.getTextureHandle() == 0L ? 0 : 1);
//				materialBuffer.putInt(materialStruct.getOffset(6) + base, material.getNormalHandle() == 0L ? 0 : 1);
//				materialBuffer.putInt(materialStruct.getOffset(7) + base, material.getRoughnessHandle() == 0L ? 0 : 1);
//				materialBuffer.putInt(materialStruct.getOffset(7) + base, 0);
//
//				base = mapStruct.getStride() * material.getMaterialIndex();
//				mapBuffer.putLong(mapStruct.getOffset(0) + base, material.getTextureHandle());
//				mapBuffer.putLong(mapStruct.getOffset(1) + base, material.getNormalHandle());
//				mapBuffer.putLong(mapStruct.getOffset(2) + base, material.getRoughnessHandle());
//			}
//
//
//		}

		if(textureCache.dirty()) {
			textureStorage[0].setImages(textureCache.getTextures(), context.samplers.SAMPLER_TRILINEAR_FILTERING, 0);
			textureStorage[1].setImages(textureCache.getTextures(), context.samplers.SAMPLER_TRILINEAR_FILTERING, 0);
		}

		int instanceIndex = 0;
		for(Model model : bufferManager.getLoadedModels()) {
			for(MeshData mesh : model.getMeshData()) {
				for(Entity entity : model.getEntities()) {
					int base = instanceStruct.getStride() * instanceIndex;
					instanceBuffer.putMatrix4f(instanceStruct.getOffset(0) + base, entity.getComponent(TransformComponent.class).getTransformationMatrix());
					instanceBuffer.putInt(instanceStruct.getOffset(1) + base, mesh.getMaterialIndex());
					instanceIndex++;
				}

				Material material = materialCache.getMaterial(mesh.getMaterialIndex());
				int base = materialStruct.getStride() * material.getMaterialIndex();

				materialBuffer.putVec4f(materialStruct.getOffset(0) + base, material.getColor(MaterialColor.DIFFUSE).div().vec4f());
				materialBuffer.putVec4f(materialStruct.getOffset(1) + base, material.getColor(MaterialColor.SPECULAR).div().vec4f());
				materialBuffer.putFloat(materialStruct.getOffset(2) + base, material.getFactor(MaterialFactor.REFLECTANCE));
				materialBuffer.putFloat(materialStruct.getOffset(3) + base, material.getFactor(MaterialFactor.ROUGHNESS_FACTOR));
				materialBuffer.putFloat(materialStruct.getOffset(4) + base, material.getFactor(MaterialFactor.METALLIC_FACTOR));
				materialBuffer.putInt(materialStruct.getOffset(5) + base, textureCache.indexOf(material.getAlbedoMapResource()));
				materialBuffer.putInt(materialStruct.getOffset(6) + base, textureCache.indexOf(material.getNormalMapResource()));
				materialBuffer.putInt(materialStruct.getOffset(7) + base, textureCache.indexOf(material.getRoughnessMapResource()));
			}
		}

		instanceBuffer.unmap();
		instanceBuffer.version++;

//		mapBuffer.unmap();
		materialBuffer.unmap();
		materialBuffer.version++;
//		mapBuffer.version++;
	}

	public void update(CommandPool commandPool, Queue queue, int currentFrame) {
		GraphicsContext context = GraphicsContext.getInstance();

		if(inFlightMaterialBuffers[currentFrame] == null || inFlightMaterialBuffers[currentFrame].getSize() < materialBuffer.getSize()) {
			Logger.info("Resizing (in-flight) material buffer");
			if(inFlightMaterialBuffers[currentFrame] != null) {
				inFlightMaterialBuffers[currentFrame].cleanup();
			}

			inFlightMaterialBuffers[currentFrame] = Buffer.BufferAllocator.createBuffer(context)
					.transferDstBuffer()
					.storageBuffer()
					.memoryUsageAuto()
					.debugName("IN_FLIGHT_MATERIAL_BUFFER")
					.allocate(materialBuffer.getSize());
		}

		if(inFlightInstanceBuffer[currentFrame] == null || inFlightInstanceBuffer[currentFrame].getSize() < instanceBuffer.getSize()) {
			Logger.info("Resizing (in-flight) instance buffer");
			if(inFlightInstanceBuffer[currentFrame] != null) {
				inFlightInstanceBuffer[currentFrame].cleanup();
			}

			inFlightInstanceBuffer[currentFrame] = Buffer.BufferAllocator.createBuffer(context)
					.transferDstBuffer()
					.storageBuffer()
					.memoryUsageAuto()
					.debugName("IN_FLIGHT_INSTANCE_BUFFER")
					.allocate(instanceBuffer.getSize());
		}

		if(inFlightMaterialBuffers[currentFrame].version != materialBuffer.version || inFlightInstanceBuffer[currentFrame].version != instanceBuffer.version) {
			CommandBuffer commandBuffer = commandPool.createOneTimePrimaryCommandBuffer();
			commandBuffer.beginRecording();

			if(inFlightMaterialBuffers[currentFrame].version != materialBuffer.version) {
				Logger.info("Transferring material buffer ({})", currentFrame);
				commandBuffer.transferBuffer(new Buffer.TransferBuffer(materialBuffer, inFlightMaterialBuffers[currentFrame]));
				inFlightMaterialBuffers[currentFrame].version = materialBuffer.version;
			}

			if(inFlightInstanceBuffer[currentFrame].version != instanceBuffer.version) {
				Logger.info("Transferring instance buffer ({})", currentFrame);
				commandBuffer.transferBuffer(new Buffer.TransferBuffer(instanceBuffer, inFlightInstanceBuffer[currentFrame]));
				inFlightInstanceBuffer[currentFrame].version = instanceBuffer.version;
			}

			commandBuffer.endRecording();
			commandBuffer.submit(queue);
			commandBuffer.cleanup(commandPool);
		}
	}

	public Buffer getInstanceBuffer(int idx) {
		return inFlightInstanceBuffer[idx];
	}

//	public Buffer getMapBuffer(int idx) {
//		return inFlightMapBuffer[idx];
//	}

	public Buffer getMaterialBuffer(int idx) {
		return inFlightMaterialBuffers[idx];
	}


	public static class InstanceStruct extends Struct {

		public InstanceStruct() {
			super(StructType.STD430);
		}

		@Override
		public Class<?> getRecord() {
			return Instance.class;
		}

		public record Instance(Matrix4f transformIndex, int materialIndex) {}
	}

	public static class MapStruct extends Struct {

		public MapStruct() {
			super(StructType.STD430);
		}

		@Override
		public Class<?> getRecord() {
			return Maps.class;
		}

		public record Maps(long albedoMap, long normalMap, long pbrMap) {}
	}




}
