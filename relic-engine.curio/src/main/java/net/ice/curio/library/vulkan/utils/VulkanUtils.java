package net.ice.curio.library.vulkan.utils;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.StorageLayout;
import net.ice.curio.graphics.object.pipeline.state.BlendingState;
import net.ice.curio.graphics.object.pipeline.state.DepthState;
import net.ice.curio.graphics.object.pipeline.Pipeline;
import net.ice.curio.graphics.object.pipeline.state.RasterizationState;
import net.ice.curio.graphics.object.resource.Texture;
import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.heirloom.math.Extent2D;
import net.ice.heirloom.math.Offset2D;
import net.ice.heirloom.math.Rect2D;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import org.tinylog.Logger;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.lwjgl.vulkan.EXTDeviceFault.*;
import static org.lwjgl.vulkan.VK10.*;

public class VulkanUtils {

    public static int getFormat(Texture.Format format) {
		if(format == null) {
			return 0;
		}
        return switch(format) {
			case RGBA32F -> VK_FORMAT_R32G32B32A32_SFLOAT;
	        case RGBA16F -> VK_FORMAT_R16G16B16A16_SFLOAT;
	        case RGBA8 -> VK_FORMAT_R8G8B8A8_SRGB;

			case RGB565 -> 0;
	        case RGB5_A1 -> 0;
	        case RGB -> 0;
	        case RG32F -> 0;
	        case RG -> 0;
			case BGRA8 -> VK_FORMAT_B8G8R8A8_SRGB;
	        case D32F -> VK_FORMAT_D32_SFLOAT;
        };
    }
	
	public static int getType(StorageLayout.Type type) {
		return switch(type) {
			case COMBINED_SAMPLER_BOUND, COMBINED_SAMPLER -> VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER;
			case UNIFORM_BUFFER -> VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER;
			case STORAGE_BUFFER -> VK_DESCRIPTOR_TYPE_STORAGE_BUFFER;
		};
	}

    public static int getPrimitiveType(Pipeline.PrimitiveType primitiveType) {
        return switch(primitiveType) {
	        case POINT -> VK_PRIMITIVE_TOPOLOGY_POINT_LIST;
	        case LINE -> VK_PRIMITIVE_TOPOLOGY_LINE_LIST;
	        case LINE_LOOP -> VK_PRIMITIVE_TOPOLOGY_LINE_LIST; //requires manually adding the first index as the last
	        case LINE_STRIP -> VK_PRIMITIVE_TOPOLOGY_LINE_STRIP;
	        case TRIANGLE -> VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST;
	        case TRIANGLE_STRIP -> VK_PRIMITIVE_TOPOLOGY_TRIANGLE_STRIP;
	        case TRIANGLE_FAN -> VK_PRIMITIVE_TOPOLOGY_TRIANGLE_FAN;
        };
    }

    public static int getPolygonMode(RasterizationState.PolygonMode polygonMode) {
        return switch(polygonMode) {
	        case FILL -> VK_POLYGON_MODE_FILL;
	        case LINE -> VK_POLYGON_MODE_LINE;
	        case POINT -> VK_POLYGON_MODE_POINT;
        };
    }

    public static int getFrontFace(RasterizationState.FrontFace frontFace) {
        return switch(frontFace) {
	        case COUNTER_CLOCKWISE -> VK_FRONT_FACE_COUNTER_CLOCKWISE;
	        case CLOCKWISE -> VK_FRONT_FACE_CLOCKWISE;
        };
    }

    public static int getCullMode(RasterizationState.CullMode cullMode) {
        return switch(cullMode) {
	        case NONE -> VK_CULL_MODE_NONE;
	        case FRONT -> VK_CULL_MODE_FRONT_BIT;
	        case BACK -> VK_CULL_MODE_BACK_BIT;
	        case FRONT_AND_BACK -> VK_CULL_MODE_FRONT_AND_BACK;
        };
    }

    public static int getCompareFunction(DepthState.CompareFunction compareFunction) {
        return switch(compareFunction) {
	        case NEVER -> VK_COMPARE_OP_NEVER;
	        case LESS -> VK_COMPARE_OP_LESS;
	        case EQUAL -> VK_COMPARE_OP_EQUAL;
	        case LESS_OR_EQUAL -> VK_COMPARE_OP_LESS_OR_EQUAL;
	        case GREATER -> VK_COMPARE_OP_GREATER;
	        case NOT_EQUAL -> VK_COMPARE_OP_NOT_EQUAL;
	        case GREATER_OR_EQUAL -> VK_COMPARE_OP_GREATER_OR_EQUAL;
	        case ALWAYS -> VK_COMPARE_OP_ALWAYS;
        };
    }

	public static int getBlendingFactor(BlendingState.BlendingFactor blendingFactor) {
		return switch(blendingFactor) {
			case ZERO -> VK_BLEND_FACTOR_ZERO;
			case ONE -> VK_BLEND_FACTOR_ONE;
			case SOURCE_COLOR -> VK_BLEND_FACTOR_SRC_COLOR;
			case ONE_MINUS_SOURCE_COLOR -> VK_BLEND_FACTOR_ONE_MINUS_SRC_COLOR;
			case DESTINATION_COLOR -> VK_BLEND_FACTOR_DST_COLOR;
			case ONE_MINUS_DESTINATION_COLOR -> VK_BLEND_FACTOR_ONE_MINUS_DST_COLOR;
			case SOURCE_ALPHA -> VK_BLEND_FACTOR_SRC_ALPHA;
			case ONE_MINUS_SOURCE_ALPHA -> VK_BLEND_FACTOR_ONE_MINUS_SRC_ALPHA;
			case DESTINATION_ALPHA -> VK_BLEND_FACTOR_DST_ALPHA;
			case ONE_MINUS_DESTINATION_ALPHA -> VK_BLEND_FACTOR_ONE_MINUS_DST_ALPHA;
			case CONSTANT_COLOR -> VK_BLEND_FACTOR_CONSTANT_COLOR;
			case ONE_MINUS_CONSTANT_COLOR -> VK_BLEND_FACTOR_ONE_MINUS_CONSTANT_COLOR;
			case CONSTANT_ALPHA -> VK_BLEND_FACTOR_CONSTANT_ALPHA;
			case ONE_MINUS_CONSTANT_ALPHA -> VK_BLEND_FACTOR_ONE_MINUS_CONSTANT_ALPHA;
		};
	}

	public static int getBlendingEquation(BlendingState.BlendingEquation blendingEquation) {
		return switch(blendingEquation) {
			case ADD -> VK_BLEND_OP_ADD;
			case SUBTRACT -> VK_BLEND_OP_SUBTRACT;
			case REVERSE_SUBTRACT -> VK_BLEND_OP_REVERSE_SUBTRACT;
			case MIN -> VK_BLEND_OP_MIN;
			case MAX -> VK_BLEND_OP_MAX;
		};
	}

    public static VkRect2D toVkRect(Rect2D rect, MemoryStack stack) {
		VkRect2D vkRect = stack == null ? VkRect2D.calloc() : VkRect2D.calloc(stack);

		return vkRect
				.offset(toVkOffset(rect.offset(), stack))
				.extent(toVkExtent(rect.extent(), stack));
	}

	public static VkOffset2D toVkOffset(Offset2D offset, MemoryStack stack) {
		VkOffset2D vkOffset = stack == null ? VkOffset2D.calloc() : VkOffset2D.calloc(stack);

		return vkOffset.set(offset.x(), offset.y());
	}

	public static VkExtent2D toVkExtent(Extent2D extent, MemoryStack stack) {
		VkExtent2D vkExtent = stack == null ? VkExtent2D.calloc() : VkExtent2D.calloc(stack);

		return vkExtent.set(extent.width(), extent.height());
	}

    public static void checkVulkan(int vkResult, String message) {
        if(vkResult != 0) {
            throw switch(vkResult) {
                case VK_NOT_READY -> new VulkanException(format(message, "VK_NOT_READY"));
                case VK_TIMEOUT -> new VulkanException(format(message, "VK_TIMEOUT"));
                case VK_EVENT_SET -> new VulkanException(format(message, "VK_EVENT_SET"));
                case VK_EVENT_RESET -> new VulkanException(format(message, "VK_EVENT_RESET"));
                case VK_INCOMPLETE -> new VulkanException(format(message, "VK_INCOMPLETE"));
                case VK_ERROR_OUT_OF_HOST_MEMORY -> new VulkanException(format(message, "VK_ERROR_OUT_OF_HOST_MEMORY"));
                case VK_ERROR_OUT_OF_DEVICE_MEMORY -> new VulkanException(format(message, "VK_ERROR_OUT_OF_DEVICE_MEMORY"));
                case VK_ERROR_INITIALIZATION_FAILED -> new VulkanException(format(message, "VK_ERROR_INITIALIZATION_FAILED"));
                case VK_ERROR_MEMORY_MAP_FAILED -> new VulkanException(format(message, "VK_ERROR_MEMORY_MAP_FAILED"));
                case VK_ERROR_LAYER_NOT_PRESENT -> new VulkanException(format(message, "VK_ERROR_LAYER_NOT_PRESENT"));
                case VK_ERROR_EXTENSION_NOT_PRESENT -> new VulkanException(format(message, "VK_ERROR_EXTENSION_NOT_PRESENT"));
                case VK_ERROR_FEATURE_NOT_PRESENT -> new VulkanException(format(message, "VK_ERROR_FEATURE_NOT_PRESENT"));
                case VK_ERROR_INCOMPATIBLE_DRIVER -> new VulkanException(format(message, "VK_ERROR_INCOMPATIBLE_DRIVER"));
                case VK_ERROR_TOO_MANY_OBJECTS -> new VulkanException(format(message, "VK_ERROR_TOO_MANY_OBJECTS"));
                case VK_ERROR_FORMAT_NOT_SUPPORTED -> new VulkanException(format(message, "VK_ERROR_FORMAT_NOT_SUPPORTED"));
                case VK_ERROR_FRAGMENTED_POOL -> new VulkanException(format(message, "VK_ERROR_FRAGMENTED_POOL"));
                case VK_ERROR_UNKNOWN -> new VulkanException(format(message, "VK_ERROR_UNKNOWN"));

				case VK_ERROR_DEVICE_LOST -> {
					try(MemoryStack stack = MemoryStack.stackPush()) {
						Logger.error("----- VULKAN DEVICE LOST -----");
						VulkanContext context = (VulkanContext) GraphicsContext.getInstance();

						VkDeviceFaultCountsEXT faultCounts = VkDeviceFaultCountsEXT.calloc(stack)
								.sType(VK_STRUCTURE_TYPE_DEVICE_FAULT_COUNTS_EXT);

						checkVulkan(context.getDevice().getFaultInfo(faultCounts, null), "Failed to enumerate fault info");

						int addressInfoCount = faultCounts.addressInfoCount();
						int vendorInfoCount = faultCounts.vendorInfoCount();
						long vendorBinarySize = faultCounts.vendorBinarySize();

						Logger.error("VK_ERROR_DEVICE_LOST Address info count: {}", addressInfoCount);
						Logger.error("VK_ERROR_DEVICE_LOST Vendor info count: {}", vendorInfoCount);
						Logger.error("VK_ERROR_DEVICE_LOST Vendor binary size: {}", vendorBinarySize);

						VkDeviceFaultAddressInfoEXT.Buffer addressInfo = VkDeviceFaultAddressInfoEXT.calloc(addressInfoCount, stack);
						VkDeviceFaultVendorInfoEXT.Buffer vendorInfo = VkDeviceFaultVendorInfoEXT.calloc(vendorInfoCount, stack);
						ByteBuffer vendorBinaryData = stack.calloc((int) vendorBinarySize);

						VkDeviceFaultInfoEXT vkDeviceFaultInfo = VkDeviceFaultInfoEXT.calloc(stack)
								.sType(VK_STRUCTURE_TYPE_DEVICE_FAULT_INFO_EXT)
								.pAddressInfos(addressInfo)
								.pVendorInfos(vendorInfo)
								.pVendorBinaryData(vendorBinaryData);

						checkVulkan(context.getDevice().getFaultInfo(faultCounts, vkDeviceFaultInfo), "Failed to get fault info");

						int i = 0;
						for(VkDeviceFaultAddressInfoKHR addrInfo : addressInfo) {
							Logger.error("--- ({}) Begin VK_ERROR_DEVICE_LOST Address info ---", i);
							Logger.error("Address Type: {}", addrInfo.addressType());
							Logger.error("Reported Address: {}", addressInfo.reportedAddress());
							Logger.error("Address Precision: {}",  addrInfo.addressPrecision());
							Logger.error("--- ({}) End VK_ERROR_DEVICE_LOST Address info ---", i);
							i++;
						}

						if(vkDeviceFaultInfo.descriptionString().isEmpty()) {
							Logger.error("VK_ERROR_DEVICE_LOST Returned an empty description string");
						} else {
							Logger.error("VK_ERROR_DEVICE_LOST Description: {}", vkDeviceFaultInfo.descriptionString());
						}

						if(vendorBinarySize > 0) {
							try(FileChannel channel = FileChannel.open(Path.of("pVendorBinaryData.bin"), StandardOpenOption.WRITE, StandardOpenOption.CREATE)) {
								while(vendorBinaryData.hasRemaining()) {
									channel.write(vendorBinaryData);
								}
							} catch(IOException e) {
								e.printStackTrace();
							}
						}

						throw new VulkanException(format(message, "VK_ERROR_DEVICE_LOST"));
					}
				}


				default -> throw new IllegalStateException("Unexpected value: " + vkResult);
            };
        }
    }

    private static String format(String message, String message2) {
        return message + " - " + message2;
    }
}
