package net.iskyla.relic.core.rendering.buffers;

import net.iskyla.curio.graphics.CommandPool;
import net.iskyla.curio.graphics.GraphicsContext;
import net.iskyla.curio.graphics.memory.Struct;
import net.iskyla.curio.graphics.memory.StructType;
import net.iskyla.curio.graphics.object.CommandBuffer;
import net.iskyla.curio.graphics.object.Queue;
import net.iskyla.curio.graphics.object.resource.Buffer;
import net.iskyla.relic.core.model.mesh.Mesh;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.List;

public class DrawCommandBuffer {

	private final List<DrawCommand> commands = new ArrayList<>();
	private final Struct struct;

	private Buffer staticCommandBuffer;
	private Buffer[] inFlightStaticCommandBuffer;

	public DrawCommandBuffer() {
		this.struct = new DrawCommandStruct();
	}

	public void init(GraphicsContext context) {
		this.staticCommandBuffer = Buffer.BufferAllocator.createBuffer(context)
				.transferSrcBuffer()
				.sequentialWrite()
				.hostVisible()
				.memoryUsageAuto()
				.debugName("STATIC_COMMAND_BUFFER")
				.allocate((long) 1000 * struct.getStride());


		this.inFlightStaticCommandBuffer = Buffer.BufferAllocator.createBuffer(context)
				.transferDstBuffer()
				.storageBuffer()
				.memoryUsageAuto()
				.indirectBuffer()
				.debugName("IN_FLIGHT_STATIC_COMMAND_BUFFER")
				.allocate((long) 1000 * struct.getStride(), 2);
	}

	public void updateSources(int currentFrame) {
		GraphicsContext context = GraphicsContext.getInstance();

		long size = (long) commands.size() * struct.getStride();

		if(staticCommandBuffer == null || size >= staticCommandBuffer.getSize()) {
			Logger.info("Resizing draw command buffer");
			if (staticCommandBuffer != null) {
				staticCommandBuffer.cleanup();
			}

			staticCommandBuffer = Buffer.BufferAllocator.createBuffer(context)
					.transferSrcBuffer()
					.sequentialWrite()
					.hostVisible()
					.memoryUsageAuto()
					.debugName("STATIC_COMMAND_BUFFER")
					.allocate(size * 2);
		}

		staticCommandBuffer.map(0);

		int baseInstance = 0;
		for(DrawCommand drawCommand : commands) {
			staticCommandBuffer.putInt(drawCommand.getMesh().getCount());
			staticCommandBuffer.putInt(drawCommand.instanceCount);
			staticCommandBuffer.putInt(drawCommand.getMesh().getIndexStartPos());
			staticCommandBuffer.putInt(drawCommand.getMesh().getVertexStartPos() / 3);
			staticCommandBuffer.putInt(baseInstance);

			baseInstance += drawCommand.instanceCount;
		}

		staticCommandBuffer.unmap();
		staticCommandBuffer.version++;
	}

	public void update(CommandPool commandPool, Queue queue, int currentFrame) {
//		Buffer buffer = this.buffer[frame];
//
//		int baseInstance = 0;
//
//		buffer.map(0);
//		buffer.position(0);
//		for(DrawCommand drawCommand : commands) {
//			buffer.putInt(drawCommand.getMesh().getCount());
//			buffer.putInt(drawCommand.instanceCount);
//			buffer.putInt(drawCommand.getMesh().getIndexStartPos());
//			buffer.putInt(drawCommand.getMesh().getVertexStartPos() / 3);
//			buffer.putInt(baseInstance);
//
//			baseInstance += drawCommand.instanceCount;
//		}
//
//		buffer.unmap();

		GraphicsContext context = GraphicsContext.getInstance();

		if(inFlightStaticCommandBuffer[currentFrame] == null || inFlightStaticCommandBuffer[currentFrame].getSize() < staticCommandBuffer.getSize()) {
			Logger.info("Resizing (in-flight) draw command buffer");
			if(inFlightStaticCommandBuffer[currentFrame] != null) {
				inFlightStaticCommandBuffer[currentFrame].cleanup();
			}

			inFlightStaticCommandBuffer[currentFrame] = Buffer.BufferAllocator.createBuffer(context)
					.transferDstBuffer()
					.storageBuffer()
					.memoryUsageAuto()
					.indirectBuffer()
					.debugName("IN_FLIGHT_STATIC_COMMAND_BUFFER")
					.allocate(staticCommandBuffer.getSize());
		}

		CommandBuffer commandBuffer = commandPool.createOneTimePrimaryCommandBuffer();
		commandBuffer.beginRecording();

		if(inFlightStaticCommandBuffer[currentFrame].version != staticCommandBuffer.version) {
			Logger.info("Transferring draw command buffer ({})", currentFrame);
			commandBuffer.transferBuffer(new Buffer.TransferBuffer(staticCommandBuffer, inFlightStaticCommandBuffer[currentFrame]));
			inFlightStaticCommandBuffer[currentFrame].version = staticCommandBuffer.version;
			commandBuffer.postTransferBufferIndirectBarrier(inFlightStaticCommandBuffer[currentFrame]);
		}

		commandBuffer.endRecording();
		commandBuffer.submit(queue);
		commandBuffer.cleanup(commandPool);
	}

	public int getDrawCount() {
		return commands.size();
	}

	public Buffer getBuffer(int currentFrame) {
		return inFlightStaticCommandBuffer[currentFrame];
	}

	public static class DrawCommand {
		private final Mesh mesh;
		private int instanceCount = 0;

		public DrawCommand(DrawCommandBuffer commandBuffer, Mesh mesh) {
			this.mesh = mesh;

			commandBuffer.commands.add(this);
		}

		public void newInstance() {
			instanceCount++;
		}

		public void destroyInstance() {
			instanceCount--;
		}

		public Mesh getMesh() {
			return mesh;
		}
	}

	public static class DrawCommandStruct extends Struct {

		public DrawCommandStruct() {
			super(StructType.RAW);
		}

		@Override
		public Class<?> getRecord() {
			return DrawCommand.class;
		}

		record DrawCommand(
				int indexCount, //amount of indices to draw
				int instanceCount, //number of instances to draw
				int firstIndex, //first index in element buffer
				int baseVertex, //value added to each index before reading to array
				int baseInstance //base instance id
		) {}
	}


}
