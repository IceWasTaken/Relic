package net.iskyla.relic.core.rendering.buffers;

import net.iskyla.curio.graphics.CommandPool;
import net.iskyla.curio.graphics.GraphicsContext;
import net.iskyla.curio.graphics.object.CommandBuffer;
import net.iskyla.curio.graphics.object.Queue;
import net.iskyla.curio.graphics.object.resource.Buffer;
import net.iskyla.relic.core.model.mesh.Mesh;
import net.iskyla.relic.core.model.mesh.MeshData;
import org.tinylog.Logger;

public class MeshBuffer {

	private boolean[] dirty = new boolean[]{false, false};
	private int staticVertexPtr = 0;
	private int staticIndexPtr = 0;
	private int staticVertexPos = 0;
	private int staticIndexPos = 0;

	private int totalBindingPosesVertices = 0;

	private Buffer staticVertexBuffer;
	private Buffer staticIndexBuffer;
	private Buffer[] inFlightStaticVertexBuffer;
	private Buffer[] inFlightStaticIndexBuffer;

	private Buffer bindingPoseBuffer;
	private Buffer bonesMatricesBuffer;
	private Buffer bonesIndicesWeightsBuffer;
	private Buffer destinationAnimationBuffer;

	private final GraphicsContext context;

	public MeshBuffer(GraphicsContext context) {
		this.context = context;
	}

	public void init(GraphicsContext context) {
		//1,000,000 vertices to start (56mb)
		this.staticVertexBuffer = Buffer.BufferAllocator.createBuffer(context)
				.transferSrcBuffer()
				.sequentialWrite()
				.hostVisible()
				.memoryUsageAuto()
				.allocate(1_000_000 * 56);

		this.staticIndexBuffer = Buffer.BufferAllocator.createBuffer(context)
				.transferSrcBuffer()
				.sequentialWrite()
				.hostVisible()
				.memoryUsageAuto()
				.allocate(1_000_000 * 4);

		this.inFlightStaticVertexBuffer = Buffer.BufferAllocator.createBuffer(context)
				.transferDstBuffer()
				.storageBuffer()
				.memoryUsageAuto()
				.vertexBuffer()
				.debugName("VERTEX_BUFFER")
				.allocate(1_000_000 * 56, 2);

		this.inFlightStaticIndexBuffer = Buffer.BufferAllocator.createBuffer(context)
				.transferDstBuffer()
				.storageBuffer()
				.memoryUsageAuto()
				.indexBuffer()
				.debugName("INDEX_BUFFER")
				.allocate(1_000_000 * 4, 2);


//		this.bindingPoseBuffer = Buffer.BufferAllocator.createBuffer(context).storageBuffer().writable().coherent().allocate(1_000_000 * 56);
//		this.bonesMatricesBuffer = Buffer.BufferAllocator.createBuffer(context).storageBuffer().writable().coherent().allocate(1_000_000 * 56);
//		this.bonesIndicesWeightsBuffer = Buffer.BufferAllocator.createBuffer(context).storageBuffer().writable().coherent().allocate(1_000_000 * 56);
//		this.destinationAnimationBuffer = Buffer.BufferAllocator.createBuffer(context).storageBuffer().writable().coherent().allocate(1_000_000 * 56);
	}

	//loads a mesh into both buffers
	public Mesh loadMesh(MeshData mesh, boolean animated) {
		if(animated) {
			return loadAnimatedMesh(mesh);
		}
		return loadStaticMesh(mesh);
	}

	private Mesh loadStaticMesh(MeshData mesh) {
		int count = mesh.getIndices().length;
		int currVertexPtr = staticVertexPtr;
		int currIndexPtr = staticIndexPtr;

		staticVertexBuffer.map(0);
		staticVertexBuffer.position(staticVertexPos);
		mesh.populateBufferWithMesh(staticVertexBuffer);
		staticVertexPos = staticVertexBuffer.position();
		staticVertexBuffer.unmap();

		staticIndexBuffer.map(0);
		staticIndexBuffer.position(staticIndexPos);
		staticIndexBuffer.putInt(mesh.getIndices());
		staticIndexPos = staticIndexBuffer.position();
		staticIndexBuffer.unmap();

		staticVertexPtr += mesh.getPositions().length;
		staticIndexPtr += mesh.getIndices().length;

		staticVertexBuffer.version++;
		staticIndexBuffer.version++;

		dirty[0] = true;
		dirty[1] = true;

		return new Mesh(mesh, currVertexPtr, currIndexPtr, count);
	}

	public void update(CommandPool commandPool, Queue queue, int currentFrame) {
		if(inFlightStaticVertexBuffer[currentFrame] == null || inFlightStaticVertexBuffer[currentFrame].getSize() < staticVertexBuffer.getSize()) {
			if(inFlightStaticVertexBuffer[currentFrame] != null) {
				inFlightStaticVertexBuffer[currentFrame].cleanup();
			}

			inFlightStaticVertexBuffer[currentFrame] = Buffer.BufferAllocator.createBuffer(context)
					.transferDstBuffer()
					.storageBuffer()
					.memoryUsageAuto()
					.vertexBuffer()
					.debugName("VERTEX_BUFFER")
					.allocate(staticVertexBuffer.getSize());

			dirty[currentFrame] = true;
		}

		if(inFlightStaticIndexBuffer[currentFrame] == null || inFlightStaticIndexBuffer[currentFrame].getSize() < staticIndexBuffer.getSize()) {
			if(inFlightStaticIndexBuffer[currentFrame] != null) {
				inFlightStaticIndexBuffer[currentFrame].cleanup();
			}

			inFlightStaticIndexBuffer[currentFrame] = Buffer.BufferAllocator.createBuffer(context)
					.transferDstBuffer()
					.storageBuffer()
					.memoryUsageAuto()
					.indexBuffer()
					.debugName("INDEX_BUFFER")
					.allocate(staticIndexBuffer.getSize());

			dirty[currentFrame] = true;
		}

		if(dirty[currentFrame]) {
			CommandBuffer commandBuffer = commandPool.createOneTimePrimaryCommandBuffer();
			commandBuffer.beginRecording();

			if(inFlightStaticVertexBuffer[currentFrame].version != staticVertexBuffer.version) {
				Logger.info("Transferring static vertex buffer ({})", currentFrame);
				commandBuffer.transferBuffer(new Buffer.TransferBuffer(staticVertexBuffer, inFlightStaticVertexBuffer[currentFrame]));
				inFlightStaticVertexBuffer[currentFrame].version = staticVertexBuffer.version;
			}

			if(inFlightStaticIndexBuffer[currentFrame].version != staticIndexBuffer.version) {
				Logger.info("Transferring static index buffer ({})", currentFrame);
				commandBuffer.transferBuffer(new Buffer.TransferBuffer(staticIndexBuffer, inFlightStaticIndexBuffer[currentFrame]));
				inFlightStaticIndexBuffer[currentFrame].version = staticIndexBuffer.version;
			}

			commandBuffer.endRecording();
			commandBuffer.submit(queue);
			commandBuffer.cleanup(commandPool);
			dirty[currentFrame] = false;
		}
	}

	private Mesh loadAnimatedMesh(MeshData mesh) {
		//mesh.populateBufferWithMesh(bindingPoseBuffer);

		int count = mesh.getIndices().length;


		return new Mesh(mesh, 0, 0, 0);
	}

	public Buffer getStaticVertexBuffer(int currentFrame) {
		return inFlightStaticVertexBuffer[currentFrame];
	}

	public Buffer getStaticIndexBuffer(int currentFrame) {
		return inFlightStaticIndexBuffer[currentFrame];
	}
}
