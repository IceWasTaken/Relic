package net.iskyla.relic.core.cache;

import net.iskyla.curio.graphics.CommandPool;
import net.iskyla.curio.graphics.GraphicsContext;
import net.iskyla.curio.graphics.object.CommandBuffer;
import net.iskyla.curio.graphics.object.Queue;
import net.iskyla.curio.graphics.object.resource.Texture;
import net.iskyla.curio.library.stb.Bitmap;
import net.iskyla.heirloom.io.resource.Resource;
import net.iskyla.heirloom.map.IndexedMap;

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
