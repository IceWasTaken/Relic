package net.ice.relic.core.cache;

import net.ice.curio.graphics.CommandPool;
import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.Storage;
import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.graphics.object.CommandBuffer;
import net.ice.curio.graphics.object.Queue;
import net.ice.curio.graphics.object.pipeline.Shader;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.stb.Bitmap;
import net.ice.heirloom.io.resource.Resource;
import net.ice.heirloom.map.IndexedMap;
import org.tinylog.Logger;

import java.util.*;

public class TextureCache {

    public static final Resource DEFAULT_TEXTURE = Resource.getResource("relic", "assets/textures/default.png");

    private boolean texturesDirty = false;
    private final IndexedMap<Resource, Texture> textureMap;

    public TextureCache() {
        textureMap = new IndexedMap<>();
    }

    public void init(GraphicsContext ctx, CommandPool commandPool, Queue queue) {
        put(DEFAULT_TEXTURE, ctx.createTexture(new Bitmap(DEFAULT_TEXTURE)));

        CommandBuffer commandBuffer = commandPool.createOneTimePrimaryCommandBuffer();
        commandBuffer.beginRecording();
        textureMap.forEach((_, texture) -> texture.init(commandBuffer));
        commandBuffer.endRecording();
        commandBuffer.submit(queue);
        textureMap.forEach((_, texture) -> texture.cleanupBuffer());
    }

    public void put(Resource resource, Texture texture) {
        texturesDirty = true;
        textureMap.put(resource, texture);
    }

//    public Texture createTexture(Resource texturePath) {
//        return textureMap.computeIfAbsent(texturePath, (res) -> graphicsContext.createTexture(new Bitmap(res)));
//    }

    public int indexOf(Resource resource) {
        return textureMap.indexOf(resource);
    }

    public boolean dirty() {
        if(texturesDirty) {
            texturesDirty = false;
            return true;
        }
        return false;
    }

    public List<Texture> getTextures() {
        return new ArrayList<>(textureMap.values());
    }
}
