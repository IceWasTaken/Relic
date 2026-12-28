package net.ice.curio.library.opengl;

import net.ice.curio.Curio;
import net.ice.curio.graphics.*;
import net.ice.curio.graphics.exception.UnsupportedGraphicsContextException;
import net.ice.curio.graphics.memory.Fence;
import net.ice.curio.graphics.object.*;
import net.ice.curio.graphics.object.pipeline.ComputePipeline;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.curio.graphics.object.resource.Buffer;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.opengl.object.*;
import net.ice.curio.library.opengl.object.dummy.GLQueue;
import net.ice.curio.library.opengl.object.dummy.GLSemaphore;
import net.ice.curio.library.opengl.object.pipeline.GLComputePipeline;
import net.ice.curio.library.opengl.object.pipeline.GLPipeline;
import net.ice.curio.library.opengl.object.texture.GLSamplers;
import net.ice.curio.library.opengl.object.texture.GLTexture2D;
import net.ice.curio.library.opengl.object.texture.GLTexture2DArray;
import net.ice.curio.library.opengl.util.GLUtil;
import net.ice.curio.library.stb.Bitmap;
import net.ice.curio.system.SystemInfo;
import net.ice.curio.window.Window;
import net.ice.curio.window.enums.WindowAttribute;
import net.ice.heirloom.color.RGBColor;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.opengl.GLDebugMessageCallback;
import org.lwjgl.system.APIUtil;
import org.tinylog.Logger;

import static org.lwjgl.opengl.ARBDirectStateAccess.*;
import static org.lwjgl.opengl.GL11.GL_UNPACK_ALIGNMENT;
import static org.lwjgl.opengl.GL11.glEnable;
import static org.lwjgl.opengl.GL11.glPixelStorei;
import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL30C.*;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_SEVERITY_HIGH;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_SEVERITY_LOW;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_SEVERITY_MEDIUM;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_SEVERITY_NOTIFICATION;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_SOURCE_API;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_SOURCE_APPLICATION;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_SOURCE_OTHER;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_SOURCE_SHADER_COMPILER;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_SOURCE_THIRD_PARTY;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_SOURCE_WINDOW_SYSTEM;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_TYPE_DEPRECATED_BEHAVIOR;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_TYPE_ERROR;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_TYPE_MARKER;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_TYPE_OTHER;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_TYPE_PERFORMANCE;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_TYPE_PORTABILITY;
import static org.lwjgl.opengl.GL43C.GL_DEBUG_TYPE_UNDEFINED_BEHAVIOR;
import static org.lwjgl.opengl.KHRDebug.*;
import static org.lwjgl.sdl.SDLVideo.SDL_GL_CONTEXT_PROFILE_CORE;
import static org.lwjgl.system.APIUtil.apiUnknownToken;

public class OpenGLContext extends GraphicsContext {

    private GLCapabilities capabilities;
    public int[] vertexArray = new int[]{-1, -1};

    public OpenGLContext(Curio curio) {
        super(curio, GraphicsContext.Backend.OPENGL);
    }


    @Override
    public void initContext() {
        this.curio.getWindow().createContext();
        this.capabilities = GL.createCapabilities();

        GLUtil.logGLInfo();

        checkCapability(capabilities.OpenGL42, "OpenGL backend requires an OpenGL 4.2 capable context");

        if(!usingRenderDoc()) {
            checkCapability(capabilities.GL_ARB_gpu_shader_int64, "OpenGL backend requires GL_ARB_gpu_shader_int64 extension");
            checkCapability(capabilities.GL_ARB_bindless_texture, "OpenGL backend requires GL_ARB_bindless_texture extension");
        }

        checkCapability(capabilities.GL_ARB_texture_filter_anisotropic, "OpenGL backend requires GL_ARB_texture_filter_anisotropic extension");
        checkCapability(capabilities.GL_ARB_direct_state_access, "OpenGL backend requires GL_ARB_direct_state_access extension");
        checkCapability(capabilities.GL_ARB_clip_control, "OpenGL backend requires GL_ARB_clip_control extension");
        checkCapability(capabilities.GL_ARB_buffer_storage, "OpenGL backend requires GL_ARB_buffer_storage extension");
        checkCapability(capabilities.GL_ARB_compute_shader, "OpenGL backend requires GL_ARB_compute_shader extension");
        checkCapability(capabilities.GL_ARB_shader_storage_buffer_object, "OpenGL backend requires GL_ARB_shader_storage_buffer extension");
        checkCapability(capabilities.GL_ARB_framebuffer_no_attachments, "OpenGL backend requires GL_ARB_framebuffer_no_attachments extension");
        checkCapability(capabilities.GL_ARB_multi_draw_indirect, "OpenGL backend requires ARB_multi_draw_indirect extension");

        if(!capabilities.GL_KHR_debug) {
            Logger.error("GL_KHR_debug not supported. Logging will lack detailed GL information.");
        }

        detectMemoryInfoExtension();

        glEnable(GL_DEBUG_OUTPUT);
        glEnable(GL_DEBUG_OUTPUT_SYNCHRONOUS);
        glEnable(GL_FRAMEBUFFER_SRGB);
        glPixelStorei(GL_UNPACK_ALIGNMENT, 1);
        //setupDebugMessageCallback();

        int not = GL_DEBUG_SEVERITY_NOTIFICATION;
        //equivalent to LWJGL's call but just filters out all notifications
        GLDebugMessageCallback cb = GLDebugMessageCallback.create(((source, type, id, severity, length, message, userParam) -> {
            if((severity != not)) {
                StringBuilder sb = new StringBuilder(300);
                sb.append("[Curio] OpenGL debug message\n");
                sb.append("\t").append("ID").append(": ").append("0x").append(Integer.toHexString(id).toUpperCase()).append("\n");
                sb.append("\t").append("Source").append(": ").append(getDebugSource(source)).append("\n");
                sb.append("\t").append("Type").append(": ").append(getDebugType(type)).append("\n");
                sb.append("\t").append("Severity").append(": ").append(getDebugSeverity(severity)).append("\n");
                sb.append("\t").append("Message").append(": ").append(GLDebugMessageCallback.getMessage(length, message)).append("\n");

                APIUtil.DEBUG_STREAM.print(sb.toString());
            }
        }));
        glDebugMessageCallback(cb, 0);

        int arr = glCreateVertexArrays();
        int vbo = glCreateBuffers();
        int idx = glCreateBuffers();
        glNamedBufferStorage(vbo, 1, 0);
        glNamedBufferStorage(idx, 1, 0);
        glVertexArrayVertexBuffer(arr, 0, vbo, 0, 0);
        glVertexArrayElementBuffer(arr, idx);
        glBindVertexArray(arr);
    }

    @Override
    public boolean supportsMultithreading() {
        return false;
    }

    @Override
    protected Samplers createSamplers() {
        return new GLSamplers(this);
    }

    @Override
    protected StorageAllocator createStorageAllocator() {
        return new GLStorageAllocator(this);
    }

    @Override
    public void setupWindowAttributes(Window window) {
        window.attribute(WindowAttribute.CONTEXT_PROFILE, SDL_GL_CONTEXT_PROFILE_CORE);
        window.attribute(WindowAttribute.CONTEXT_VERSION_MAJOR, 4);
        window.attribute(WindowAttribute.CONTEXT_VERSION_MINOR, 2);
        window.attribute(WindowAttribute.CONTEXT_DEBUG, true);
    }

    @Override
    public Buffer createBuffer(long size, int flags, String debugName) {
        return new GLBuffer(this, size, flags, debugName);
    }

    @Override
    public CommandPool createCommandPool(int familyIndex, boolean supportReset) {
        return new GLCommandPool();
    }

    @Override
    public void useBuffers(CommandBuffer commandBuffer, Buffer vertexBuffer, Buffer indexBuffer, int currentFrame, boolean useShort) {
        if(vertexArray[currentFrame] == -1) {
            this.vertexArray[currentFrame] = glCreateVertexArrays();
            int vertexArray = this.vertexArray[currentFrame];

            glVertexArrayAttribFormat(vertexArray, 0, 3, GL_FLOAT, false, 0);
            glVertexArrayAttribFormat(vertexArray, 1, 3, GL_FLOAT, false, 12);
            glVertexArrayAttribFormat(vertexArray, 2, 3, GL_FLOAT, false, 24);
            glVertexArrayAttribFormat(vertexArray, 3, 3, GL_FLOAT, false, 36);
            glVertexArrayAttribFormat(vertexArray, 4, 2, GL_FLOAT, false, 48);

            glVertexArrayAttribBinding(vertexArray, 0, 0);
            glVertexArrayAttribBinding(vertexArray, 1, 0);
            glVertexArrayAttribBinding(vertexArray, 2, 0);
            glVertexArrayAttribBinding(vertexArray, 3, 0);
            glVertexArrayAttribBinding(vertexArray, 4, 0);

            glEnableVertexArrayAttrib(vertexArray, 0);
            glEnableVertexArrayAttrib(vertexArray, 1);
            glEnableVertexArrayAttrib(vertexArray, 2);
            glEnableVertexArrayAttrib(vertexArray, 3);
            glEnableVertexArrayAttrib(vertexArray, 4);
        }

        glVertexArrayVertexBuffer(vertexArray[currentFrame], 0, vertexBuffer.getID(), 0, 56);
        glVertexArrayElementBuffer(vertexArray[currentFrame], indexBuffer.getID());
        glBindVertexArray(vertexArray[currentFrame]);
    }

    @Override
    public Attachment createColorAttachment(int width, int height, int layers, Texture.Format format, RGBColor color) {
        return GLAttachment.newColorAttachment(this, width, height, layers, format, color);
    }

    @Override
    public Attachment[] createSwapChainAttachments(Texture.Format format, RGBColor color) {
        return new Attachment[1];
    }

    @Override
    public Attachment createDepthAttachment(int width, int height, int layers, Texture.Format format, RGBColor color) {
        return GLAttachment.newDepthAttachment(this, width, height, layers, format, color);
    }

    @Override
    public StorageLayout createStorageLayout(StorageLayout.Layout[] layouts) {
        return new GLStorageLayout(layouts);
    }

    @Override
    public SwapChain createSwapChain(int reqImages, boolean vsync) {
        return new GLSwapChain(this, vsync);
    }

    @Override
    public Texture createTexture(Bitmap bitmap) {
        return GLTexture2D.createTextureWithMipmaps(
                this,
                Texture.Format.RGBA8,
                bitmap
        );
    }

    @Override
    public Texture createTexture(int width, int height, Texture.Format format) {
        return GLTexture2D.createEmptyTexture(this, format, width, height);
    }

    @Override
    public Texture createTexture(int width, int height, int layers, Texture.Format format) {
        if(layers > 1) {
            return GLTexture2DArray.createEmptyTexture(this, format, width, height, layers);
        } else {
            return GLTexture2D.createEmptyTexture(this, format, width, height);
        }
    }

    @Override
    public RenderPassInput createRenderPassInput(RenderPassInput.VertexInput input) {
        return new GLRenderPassInput(this, input);
    }

    @Override
    public RenderingInfo createRenderingInfo(RenderingInfo renderingInfo) {
        return renderingInfo;
    }

    @Override
    public Pipeline createPipeline(Pipeline.PipelineBuilder pipelineBuilder) {
        return new GLPipeline(this, pipelineBuilder);
    }

    @Override
    public Pipeline createSwapChainPipeline(Pipeline.PipelineBuilder builder) {
        return new GLPipeline(this, builder);
    }

    @Override
    public Queue createPresentationQueue() {
        return new GLQueue();
    }

    @Override
    public Queue createGraphicsQueue() {
        return new GLQueue();
    }

    @Override
    public Semaphore createSemaphore() {
        return new GLSemaphore();
    }

    @Override
    public ComputePipeline createComputePipeline(String programName, StorageLayout[] layouts, int pushConstantsRange) {
        return new GLComputePipeline(this, programName);
    }

    @Override
    public Fence createFence(boolean signaled) {
        return new GLFence(signaled);
    }

    @Override
    protected SwapChain createSwapChain() {
        return new GLSwapChain(this, false);
    }

    public void cleanup() {
        GL.destroy();
        capabilities = null;
    }

    public void clearErrors() {
        while(glGetError() != GL_NO_ERROR);
    }

    private void checkCapability(boolean capability, String msg) {
        if(!capability) {
            throw new UnsupportedGraphicsContextException("[OpenGLContext] " + msg);
        }
    }

    private void detectMemoryInfoExtension() {
        if(capabilities.GL_NVX_gpu_memory_info) {
            Logger.info("Using GL_NVX_gpu_memory_info extension for graphics memory information.");

            return;
        }
        if(capabilities.GL_ATI_meminfo) {
            Logger.info("Using GL_ATI_meminfo extension for graphics memory information.");

            return;
        }
        Logger.error("Unable to find suitable graphics memory info extension. No graphics memory usage info will be available.");
    }

    private String getDebugSource(int source) {
		return switch (source) {
		    case GL_DEBUG_SOURCE_API -> "API";
		    case GL_DEBUG_SOURCE_WINDOW_SYSTEM -> "WINDOW SYSTEM";
		    case GL_DEBUG_SOURCE_SHADER_COMPILER -> "SHADER COMPILER";
		    case GL_DEBUG_SOURCE_THIRD_PARTY -> "THIRD PARTY";
		    case GL_DEBUG_SOURCE_APPLICATION -> "APPLICATION";
		    case GL_DEBUG_SOURCE_OTHER -> "OTHER";
		    default -> apiUnknownToken(source);
	    };
    }

    private String getDebugType(int type) {
		return switch (type) {
		    case GL_DEBUG_TYPE_ERROR -> "ERROR";
		    case GL_DEBUG_TYPE_DEPRECATED_BEHAVIOR -> "DEPRECATED BEHAVIOR";
		    case GL_DEBUG_TYPE_UNDEFINED_BEHAVIOR -> "UNDEFINED BEHAVIOR";
		    case GL_DEBUG_TYPE_PORTABILITY -> "PORTABILITY";
		    case GL_DEBUG_TYPE_PERFORMANCE -> "PERFORMANCE";
		    case GL_DEBUG_TYPE_OTHER -> "OTHER";
		    case GL_DEBUG_TYPE_MARKER -> "MARKER";
		    default -> apiUnknownToken(type);
	    };
    }

    private String getDebugSeverity(int severity) {
		return switch (severity) {
		    case GL_DEBUG_SEVERITY_HIGH -> "HIGH";
		    case GL_DEBUG_SEVERITY_MEDIUM -> "MEDIUM";
		    case GL_DEBUG_SEVERITY_LOW -> "LOW";
		    case GL_DEBUG_SEVERITY_NOTIFICATION -> "NOTIFICATION";
		    default -> apiUnknownToken(severity);
	    };
    }
}

