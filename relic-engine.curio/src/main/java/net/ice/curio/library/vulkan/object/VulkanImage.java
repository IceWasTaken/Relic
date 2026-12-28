package net.ice.curio.library.vulkan.object;

import net.ice.curio.library.stb.Bitmap;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.texture.VulkanTexture;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.vma.VmaAllocationCreateInfo;
import org.lwjgl.vulkan.VkImageCreateInfo;

import java.nio.LongBuffer;

import static net.ice.curio.graphics.object.resource.Texture.log2;
import static net.ice.curio.library.vulkan.utils.VulkanUtils.*;
import static org.lwjgl.util.vma.Vma.*;
import static org.lwjgl.vulkan.VK10.*;

public final class VulkanImage {

    private final int width;
    private final int height;
    private final int mipmapLevels;

    private final long vkImage;
    private final long allocation;

    public VulkanImage(
            VulkanContext context,
            Bitmap bitmap,
            boolean useMipmaps,
            VulkanTexture.VulkanTextureContext ctx,
            int layers,
            int usage
    ) {
        this.width = bitmap.getWidth();
        this.height = bitmap.getHeight();

        if(useMipmaps) {
            mipmapLevels = (int) Math.floor(log2(Math.max(width, height))) + 1;
        } else {
            mipmapLevels = 1;
        }

        try(MemoryStack stack = MemoryStack.stackPush()) {
            VkImageCreateInfo imageCreateInfo = VkImageCreateInfo.calloc(stack)
                    .sType(VK_STRUCTURE_TYPE_IMAGE_CREATE_INFO)
                    .imageType(ctx.imageType())
                    .format(ctx.format())
                    .extent(ex -> ex
                            .width(bitmap.getWidth())
                            .height(bitmap.getHeight())
                            .depth(1)
                    )
                    .mipLevels(mipmapLevels)
                    .arrayLayers(layers)
                    .samples(1)
                    .initialLayout(VK_IMAGE_LAYOUT_UNDEFINED)
                    .sharingMode(VK_SHARING_MODE_EXCLUSIVE)
                    .tiling(VK_IMAGE_TILING_OPTIMAL)
                    .usage(usage);

            VmaAllocationCreateInfo aInfo = VmaAllocationCreateInfo.calloc(stack)
                    .usage(VMA_MEMORY_USAGE_AUTO)
                    .flags(VMA_ALLOCATION_CREATE_DEDICATED_MEMORY_BIT)
                    .priority(1.0f);

            PointerBuffer allocation = stack.callocPointer(1);
            LongBuffer handleBuffer = stack.callocLong(1);
            checkVulkan(
                    context.getVMAInstance().createImage(imageCreateInfo, aInfo, handleBuffer, allocation), "Failed to create image"
            );

            this.vkImage = handleBuffer.get(0);
            this.allocation = allocation.get(0);
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getMipmapLevels() {
        return mipmapLevels;
    }

    public long getVkImage() {
        return vkImage;
    }
}
