package net.ice.curio.graphics.object.resource;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.library.stb.Bitmap;
import org.lwjgl.system.MemoryStack;

public abstract class Texture {

    protected final int width;
    protected final int height;

    protected final Bitmap image;

    protected final GraphicsContext context;

    public abstract void init(CommandBuffer commandBuffer);
    public abstract void cleanupBuffer();
    public abstract void cleanup();
    public abstract long getHandle();

    protected Texture(GraphicsContext context, Bitmap image) {
        this.context = context;
        this.image = image;
        this.width = image.getWidth();
        this.height = image.getHeight();
    }

    //mainly used for the openGL implementation
    public int getID(){
        return (int) getHandle();
    }

    public static double log2(double x) {
        return Math.log(x) / Math.log(2);
    }

    public Bitmap getImage() {
        return image;
    }

    public enum Format {
        RGBA32F,
        RGBA16F,
        RGBA8,

        RGB565,
        RGB5_A1,
        RGB,

        RG32F,
        RG,

        BGRA8,

        D32F
    }



}
