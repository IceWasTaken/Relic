package net.ice.curio.library.opengl.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.resource.Buffer;
import org.tinylog.Logger;

import java.nio.ByteBuffer;

import static net.ice.curio.graphics.object.resource.Buffer.BufferAllocator.*;
import static net.ice.curio.library.opengl.util.GLUtil.checkGL;
import static org.lwjgl.opengl.ARBDirectStateAccess.*;
import static org.lwjgl.opengl.ARBShaderStorageBufferObject.GL_SHADER_STORAGE_BUFFER;
import static org.lwjgl.opengl.GL15C.glBindBuffer;
import static org.lwjgl.opengl.GL15C.glDeleteBuffers;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL40C.GL_DRAW_INDIRECT_BUFFER;
import static org.lwjgl.opengl.KHRDebug.GL_BUFFER;
import static org.lwjgl.opengl.KHRDebug.glObjectLabel;

public final class GLBuffer extends Buffer {

    public static int STORAGE_BUFFER = GL_SHADER_STORAGE_BUFFER;

    private final int handle;
    private final int glFlags;
    private ByteBuffer mapping;

    /// [GL Wiki Reference](https://wikis.khronos.org/opengl/Buffer_Object)
    public GLBuffer(GraphicsContext context, long size, int flags, String debugName) {
        super(context, size, flags, debugName);

        this.handle = glCreateBuffers();
        this.glFlags = processFlags(flags);

        glObjectLabel(GL_BUFFER, handle, debugName);

        checkGL(() -> glNamedBufferStorage(handle, size, glFlags), "[GLBuffer]: Failed to allocate storage");
    }

    @Override
    public long getAddress() {
        return 0;
    }

    private int processFlags(int flags) {
        int newFlags = 0;

        //this fucking KILLS performance
        //if((flags & HOST_VISIBLE) != 0) newFlags = newFlags | GL_MAP_READ_BIT;
        if((flags & HOST_VISIBLE) != 0) newFlags = newFlags | GL_MAP_WRITE_BIT;
        //if((flags & MEMORY_PROPERTY_HOST_VISIBLE) != 0) newFlags = newFlags | GL_MAP_COHERENT_BIT;
        //if((flags & MEMORY_PROPERTY_HOST_VISIBLE) != 0) newFlags = newFlags | GL_MAP_PERSISTENT_BIT;

        return newFlags;
    }

    public Buffer resize() {
        GLBuffer newBuffer = new GLBuffer(context, size * 2, glFlags, debugName);
        newBuffer.used = used;
        newBuffer.position(mapping.position());

        checkGL(() -> glCopyNamedBufferSubData(handle, newBuffer.handle, 0, 0, size), "[GLBuffer]: Failed to copy buffer");
        cleanup();

        Logger.info("[GLBuffer]: Resized buffer to {} bytes", newBuffer.size);

        return newBuffer;
    }

    @Override
    public GLBuffer bind(int target) {
        checkGL(() -> glBindBuffer(target, handle), "[GLBuffer]: Failed to bind buffer");
        return this;
    }

    public GLBuffer bindIndirect() {
        checkGL(() -> glBindBuffer(GL_DRAW_INDIRECT_BUFFER, handle), "[GLBuffer]: Failed to bind indirect buffer");
        return this;
    }

    @Override
    public void flush() {
        glFlushMappedNamedBufferRange(handle, 0, 0);
    }

    @Override
    public Buffer bind(int target, int index) {
        checkGL(() -> glBindBufferBase(target, index, handle), "");
        return this;
    }

    @Override
    public ByteBuffer map(long offset) {
//        if(mapping == null) {
//            this.mapping = checkGL(() -> glMapNamedBufferRange(handle, offset, size - offset, glFlags | GL_MAP_FLUSH_EXPLICIT_BIT), "[GLBuffer]: Failed to map buffer");
//        }
        if(mapping == null) {
            this.mapping = glMapNamedBufferRange(handle, offset, size - offset, glFlags | GL_MAP_FLUSH_EXPLICIT_BIT);
        }
        return mapping;
    }

    @Override
    public ByteBuffer getMapping() {
        return mapping;
    }

    public void unmap() {
        glUnmapNamedBuffer(handle);
        mapping = null;
    }

    public void cleanup() {
        if(mapping != null) {
            unmap();
        }
        glDeleteBuffers(handle);
    }

    @Override
    public int getID() {
        return handle;
    }
}

