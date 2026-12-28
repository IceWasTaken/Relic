package net.ice.curio.graphics.object.resource;

import net.ice.curio.graphics.GraphicsContext;
import org.joml.*;

import java.nio.ByteBuffer;

public abstract class Buffer {

    public int version;

    protected final int flags;
    protected final long size;
    protected final String debugName;

    protected int used = 0;

    protected final GraphicsContext context;

    protected Buffer(GraphicsContext context, long size, int flags, String debugName) {
        this.debugName = debugName;
        this.version = 0;
        this.context = context;
        this.size = size;
        this.flags = flags;
    }

    public long getSize() {
        return size;
    }

    public abstract long getAddress();
    public abstract ByteBuffer map(long offset);
    public abstract void unmap();
    public abstract void cleanup();

    public Buffer bind(int target){
        return this;
    }

    public Buffer bind(int target, int idx){
        return this;
    }

    public Buffer bindIndirect(){
        return this;
    }

    public abstract void flush();

    public long getHandle() {
        return 0;
    }

    public int getID() {
        return 0;
    }

    public int getUsed() {
        return used;
    }

    public Buffer resize() {
        return this;
    }

    protected abstract ByteBuffer getMapping();

    public void put(int pos, byte value) {
        getMapping().put(pos, value);
        used += 1;
    }

    public void put(byte value) {
        getMapping().put(value);
        used += 1;
    }

    public void put(byte[] value) {
        getMapping().put(value);
        used += value.length;
    }

    public void put(int pos, byte[] value) {
        getMapping().put(pos, value);
        used += value.length;
    }

    public void put(ByteBuffer value) {
        getMapping().put(value);
        used += value.limit();
    }

    public void putShort(int pos, short value) {
        getMapping().putShort(pos, value);
        used += 2;
    }

    public void putInt(int pos, int value) {
        getMapping().putInt(pos, value);
        used += 4;
    }

    public void putLong(int pos, long value) {
        getMapping().putLong(pos, value);
        used += 8;
    }

    public void putFloat(int pos, float value) {
        getMapping().putFloat(pos, value);
        used += 4;
    }

    public void putDouble(int pos, double value) {
        getMapping().putDouble(pos, value);
        used += 8;
    }

    public void putVec2f(int pos, Vector2f value) {
        putFloat(pos, value.x);
        putFloat(pos + 4, value.y);
    }

    public void putVec3f(int pos, Vector3f value) {
        putFloat(pos, value.x);
        putFloat(pos + 4, value.y);
        putFloat(pos + 8, value.z);
    }

    public void putVec3f(Vector3f value) {
        putFloat(value.x);
        putFloat(value.y);
        putFloat(value.z);
    }

    public void putVec4f(int pos, Vector4f value) {
        putFloat(pos, value.x);
        putFloat(pos + 4, value.y);
        putFloat(pos + 8, value.z);
        putFloat(pos + 12, value.w);
    }

    public void putVec4f(Vector4f value) {
        putFloat(value.x);
        putFloat(value.y);
        putFloat(value.z);
        putFloat(value.w);
    }

    public void putShort(short value) {
        getMapping().putShort(value);
        used += 2;
    }

    public void putInt(int value) {
        getMapping().putInt(value);
        used += 4;
    }

    public void putLong(long value) {
        getMapping().putLong(value);
        used += 8;
    }

    public void putFloat(float value) {
        getMapping().putFloat(value);
        used += 4;
    }

    public void putDouble(double value) {
        getMapping().putDouble(value);
        used += 8;
    }

    public void putShort(int pos, short[] value) {
        getMapping().asShortBuffer().put(pos / 2, value);
        used += 2 * value.length;
    }

    public void putInt(int pos, int[] value) {
        getMapping().asIntBuffer().put(pos / 4, value);
        used += 4 * value.length;
    }

    public void putLong(int pos, long[] value) {
        getMapping().asLongBuffer().put(pos / 8, value);
        used += 8 * value.length;
    }

    public void putFloat(int pos, float[] value) {
        getMapping().asFloatBuffer().put(pos / 4, value);
        used += 4 * value.length;
    }

    public void putDouble(int pos, double[] value) {
        getMapping().asDoubleBuffer().put(pos / 8, value);
        used += 8 * value.length;
    }

    public void putShort(short[] value) {
        getMapping().asShortBuffer().put(value);
        getMapping().position(getMapping().position() + value.length * 2);
        used += 2 * value.length;
    }

    public void putInt(int[] value) {
        getMapping().asIntBuffer().put(value);
        getMapping().position(getMapping().position() + value.length * 4);
        used += 4 * value.length;
    }

    public void putLong(long[] value) {
        getMapping().asLongBuffer().put(value);
        getMapping().position(getMapping().position() + value.length * 8);
        used += 8 * value.length;
    }

    public void putFloat(float[] value) {
        getMapping().asFloatBuffer().put(value);
        getMapping().position(getMapping().position() + value.length * 4);
        used += 4 * value.length;
    }

    public void putDouble(double[] value) {
        getMapping().asDoubleBuffer().put(value);
        getMapping().position(getMapping().position() + value.length * 8);
        used += 8 * value.length;
    }

    public void putMatrix4f(int pos, Matrix4f matrix) {
        float[] arr = new float[16];
        matrix.get(arr);
        putFloat(pos, arr);
    }

    public void putMatrix4f(Matrix4f matrix) {
        float[] arr = new float[16];
        matrix.get(arr);
        putFloat(arr);
    }

    public float readFloat(int pos) {
        return getMapping().getFloat(pos);
    }

    public int readInt(int pos) {
        return getMapping().getInt(pos);
    }

    public void position(int position) {
        getMapping().position(position);
    }

    public int position() {
        return getMapping().position();
    }

    public void flip() {
        getMapping().flip();
    }

    public int remaining() {
        return getMapping().limit() - getMapping().position();
    }

    public static class BufferAllocator {

        //mainly vulkan usage bits
        public static final int FLAG_USAGE_TRANSFER_SOURCE = 0x01 << 8;
        public static final int FLAG_USAGE_TRANSFER_DESTINATION = 0x02 << 8;
        public static final int FLAG_USAGE_UNIFORM_BUFFER = 0x04 << 8;
        public static final int FLAG_USAGE_STORAGE_BUFFER = 0x08 << 8;
        public static final int FLAG_USAGE_VERTEX_BUFFER = 0x10 << 8;
        public static final int FLAG_USAGE_INDEX_BUFFER = 0x20 << 8;
        public static final int FLAG_USAGE_INDIRECT_BUFFER = 0x40 << 8;
        public static final int FLAG_USAGE_SHADER_DEVICE_ADDRESS = 0x80 << 8;

        //vma usage
        public static final int MEMORY_USAGE_AUTO = 0x01 << 16;
        public static final int MEMORY_USAGE_AUTO_PREFER_DEVICE = 0x02 << 16;

        //vma flags
        public static final int SEQUENTIAL_WRITE = 0x01 << 16;

        //required flags
        public static final int HOST_VISIBLE = 0x04 << 16;

        private int flags = 0;
        private String debugName = "GENERIC_BUFFER";

        private final GraphicsContext context;

        BufferAllocator(GraphicsContext context) {
            this.context = context;
        }

        public static BufferAllocator createBuffer(GraphicsContext context) {
            return new BufferAllocator(context);
        }

        public BufferAllocator transferSrcBuffer() {
            flags = flags | FLAG_USAGE_TRANSFER_SOURCE;
            return this;
        }

        public BufferAllocator transferDstBuffer() {
            flags = flags | FLAG_USAGE_TRANSFER_DESTINATION;
            return this;
        }

        public BufferAllocator uniformBuffer() {
            flags = flags | FLAG_USAGE_UNIFORM_BUFFER;
            return this;
        }

        public BufferAllocator storageBuffer() {
            flags = flags | FLAG_USAGE_STORAGE_BUFFER;
            return this;
        }

        public BufferAllocator vertexBuffer() {
            flags = flags | FLAG_USAGE_VERTEX_BUFFER;
            return this;
        }

        public BufferAllocator indexBuffer() {
            flags = flags | FLAG_USAGE_INDEX_BUFFER;
            return this;
        }

        public BufferAllocator indirectBuffer() {
            flags = flags | FLAG_USAGE_INDIRECT_BUFFER;
            return this;
        }

        public BufferAllocator shaderDeviceAddressBuffer() {
            flags = flags | FLAG_USAGE_SHADER_DEVICE_ADDRESS;
            return this;
        }

        public BufferAllocator preferDeviceMemory() {
            flags = flags | MEMORY_USAGE_AUTO_PREFER_DEVICE;
            return this;
        }

        public BufferAllocator memoryUsageAuto() {
            flags = flags | MEMORY_USAGE_AUTO;
            return this;
        }

        public BufferAllocator sequentialWrite() {
            flags = flags | SEQUENTIAL_WRITE;
            return this;
        }

        public BufferAllocator hostVisible() {
            flags = flags | HOST_VISIBLE;
            return this;
        }

        public BufferAllocator flag(int flag) {
            flags = flags | flag;
            return this;
        }

        public BufferAllocator debugName(String name) {
            this.debugName = name;
            return this;
        }

        public Buffer allocate(long size) {
            return context.createBuffer(size, flags, debugName);
        }

        public Buffer[] allocate(long size, int count) {
            Buffer[] buffers = new Buffer[count];
            for (int i = 0; i < count; i++) {
                buffers[i] = context.createBuffer(size, flags, debugName);
            }

            return buffers;
        }
    }

    public record TransferBuffer(Buffer source, Buffer destination) {}
}
