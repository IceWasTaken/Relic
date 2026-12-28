package net.ice.curio.library.vulkan.object.texture;

import net.ice.curio.library.stb.Bitmap;
import net.ice.curio.library.vulkan.VulkanContext;

import static org.lwjgl.vulkan.VK10.VK_IMAGE_TYPE_2D;

public class Vulkan2DTextureArray extends VulkanTexture {

	private final int layerCount;

	public Vulkan2DTextureArray(
			VulkanContext context,
			Bitmap bitmap,
			Format format,
			boolean useMipmaps,
			int layerCount,
			int usage
	) {
		this.layerCount = layerCount;

		super(context, bitmap, format, useMipmaps, layerCount, usage);
	}

	public Vulkan2DTextureArray(
			VulkanContext context,
			Format format,
			int width,
			int height,
			boolean useMipmaps,
			int layerCount,
			int usage
	) {
		this.layerCount = layerCount;

		super(context, new Bitmap(width, height, 4, null), format, useMipmaps, layerCount, usage);
	}

	public static Vulkan2DTextureArray createTexture(VulkanContext context, Bitmap bitmap, Format format, int layerCount, int usage) {
		return new Vulkan2DTextureArray(context, bitmap, format, false, layerCount, usage);
	}

	public static Vulkan2DTextureArray createTextureWithMipmaps(VulkanContext context, Bitmap bitmap, Format format, int layerCount, int usage) {
		return new Vulkan2DTextureArray(context, bitmap, format, true, layerCount, usage);
	}

	public static Vulkan2DTextureArray createEmptyTexture(VulkanContext context, Format format, int width, int height, int layerCount, int usage) {
		return new Vulkan2DTextureArray(context, format, width, height, false, layerCount, usage);
	}

	public static Vulkan2DTextureArray createEmptyTextureWithMipmaps(VulkanContext context, Format format, int width, int height, int layerCount, int usage) {
		return new Vulkan2DTextureArray(context, format, width, height, true, layerCount, usage);
	}


	@Override
	public int getImageType() {
		return VK_IMAGE_TYPE_2D;
	}

	@Override
	public int getLayerCount() {
		return layerCount;
	}
}
