package net.ice.curio.library.vulkan.object.texture;

import net.ice.curio.library.stb.Bitmap;
import net.ice.curio.library.vulkan.VulkanContext;

import static org.lwjgl.vulkan.VK10.VK_IMAGE_TYPE_2D;

public class Vulkan2DTexture extends VulkanTexture {

	private Vulkan2DTexture(
			VulkanContext context,
			Bitmap bitmap,
			Format format,
			boolean useMipmaps,
			int usage
	) {
		super(context, bitmap, format, useMipmaps, 1, usage);
	}

	private Vulkan2DTexture(
			VulkanContext context,
			Format format,
			int width,
			int height,
			boolean useMipmaps,
			int usage
	) {
		super(context, new Bitmap(width, height, 4, null), format, useMipmaps, 1, usage);
	}

	private Vulkan2DTexture(VulkanContext context, int i) {
		super(context, i);
	}

	public static Vulkan2DTexture createTexture(VulkanContext context, Bitmap bitmap, Format format, int usage) {
		return new Vulkan2DTexture(context, bitmap, format, false, usage);
	}

	public static Vulkan2DTexture createTextureWithMipmaps(VulkanContext context, Bitmap bitmap, Format format, int usage) {
		return new Vulkan2DTexture(context, bitmap, format, true, usage);
	}

	public static Vulkan2DTexture createEmptyTexture(VulkanContext context, Format format, int width, int height, int usage) {
		return new Vulkan2DTexture(context, format, width, height, false, usage);
	}

	public static Vulkan2DTexture createEmptyTextureWithMipmaps(VulkanContext context, Format format, int width, int height, int usage) {
		return new Vulkan2DTexture(context, format, width, height, true, usage);
	}

	public static Vulkan2DTexture createSwapChainTexture(VulkanContext context, int i) {
		return new Vulkan2DTexture(context, i);
	}

	@Override
	public int getImageType() {
		return VK_IMAGE_TYPE_2D;
	}

	@Override
	public int getLayerCount() {
		return 1;
	}
}
