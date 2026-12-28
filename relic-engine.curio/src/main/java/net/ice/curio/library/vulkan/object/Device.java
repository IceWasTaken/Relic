package net.ice.curio.library.vulkan.object;

import net.ice.curio.library.vulkan.VulkanContext;
import net.ice.curio.library.vulkan.object.structure.PhysicalDeviceFeatures;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import org.tinylog.Logger;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.LongBuffer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.vulkan.EXTDebugUtils.vkSetDebugUtilsObjectNameEXT;
import static org.lwjgl.vulkan.EXTDeviceFault.VK_EXT_DEVICE_FAULT_EXTENSION_NAME;
import static org.lwjgl.vulkan.EXTDeviceFault.vkGetDeviceFaultInfoEXT;
import static org.lwjgl.vulkan.VK10.*;

public class Device {

    public static final Set<String> REQUIRED_EXTENSIONS = PhysicalDevice.REQUIRED_EXTENSIONS;
    public static final Set<String> OPTIONAL_EXTENSIONS = Set.of(

    );

    private final VkDevice vkDevice;

    public Device(VulkanContext context) {
        Logger.info("Creating device");

        try(MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer extensions = createDeviceExtensions(context.getPhysicalDevice(), stack);

            VkQueueFamilyProperties.Buffer queuePropertiesBuffer = context.getPhysicalDevice().getVkQueueFamilyProperties();
            int queueFamilyCount = queuePropertiesBuffer.capacity();
            VkDeviceQueueCreateInfo.Buffer deviceQueueCreateInfo = VkDeviceQueueCreateInfo.calloc(queueFamilyCount, stack);

            for (int i = 0; i < queueFamilyCount; i++) {
                FloatBuffer p = stack.callocFloat(queuePropertiesBuffer.get(i).queueCount());
                deviceQueueCreateInfo.get(i).sType$Default().queueFamilyIndex(i).pQueuePriorities(p);
            }

            PhysicalDeviceFeatures physicalDeviceFeatures = new PhysicalDeviceFeatures();

            physicalDeviceFeatures.features()
                    .samplerAnisotropy()
                    .geometryShader()
                    .shaderInt64()
                    .drawIndirectFirstInstance()
                    .multiDrawIndirect()
                    .depthClamp();

            physicalDeviceFeatures.features12()
                    .bufferDeviceAddress()
                    .scalarBlockLayout()
                    .descriptorBindingPartiallyBound();

            physicalDeviceFeatures.features13()
                    .dynamicRendering()
                    .synchronization2();

            VkPhysicalDeviceFaultFeaturesKHR faultFeatures = VkPhysicalDeviceFaultFeaturesKHR.calloc(stack)
                    .sType$Default()
                    .deviceFault(true)
                    .deviceFaultVendorBinary(false);

            physicalDeviceFeatures.pNext(faultFeatures.address());

            VkDeviceCreateInfo deviceCreateInfo = VkDeviceCreateInfo.calloc(stack)
                    .sType$Default()
                    .pNext(physicalDeviceFeatures.createStruct(stack).address())
                    .ppEnabledExtensionNames(extensions)
                    .pQueueCreateInfos(deviceQueueCreateInfo);

            PointerBuffer pb = stack.mallocPointer(1);
            checkVulkan(vkCreateDevice(context.getPhysicalDevice().getVkPhysicalDevice(), deviceCreateInfo, null, pb), "Failed to create device");

            this.vkDevice = new VkDevice(pb.get(0), context.getPhysicalDevice().getVkPhysicalDevice(), deviceCreateInfo);
        }
    }


    private PointerBuffer createDeviceExtensions(PhysicalDevice physicalDevice, MemoryStack stack) {
        List<ByteBuffer> extensions = new ArrayList<>();
        Set<String> reqCopy = new HashSet<>(REQUIRED_EXTENSIONS);

        for(String extension : getAllExtensions(physicalDevice)) {
            if(reqCopy.contains(extension)) {
                Logger.debug("Using extension: [{}]", extension);
                extensions.add(stack.ASCII(extension));
                reqCopy.remove(extension);
            } else if(OPTIONAL_EXTENSIONS.contains(extension)) {
                extensions.add(stack.ASCII(extension));
            }

            switch(physicalDevice.getVendor()) {
				case AMD -> {
                    if(AMDBufferMarker.VK_AMD_BUFFER_MARKER_EXTENSION_NAME.equals(extension)) {
                        Logger.info("Diagnostic extension found (AMD)");
                        extensions.add(stack.ASCII(AMDBufferMarker.VK_AMD_BUFFER_MARKER_EXTENSION_NAME));
                    }
                }
				case NVIDIA -> {
                    if(NVDeviceDiagnosticCheckpoints.VK_NV_DEVICE_DIAGNOSTIC_CHECKPOINTS_EXTENSION_NAME.equals(extension)) {
                        Logger.info("Diagnostic extension found (NVIDIA)");
                        extensions.add(stack.ASCII(NVDeviceDiagnosticCheckpoints.VK_NV_DEVICE_DIAGNOSTIC_CHECKPOINTS_EXTENSION_NAME));
                    }
                }
            }
        }

        if(!reqCopy.isEmpty()) {
            throw new IllegalStateException(
                    "Required Vulkan extensions not supported: " + reqCopy
            );
        }

        PointerBuffer result = stack.mallocPointer(extensions.size());
        extensions.forEach(result::put);

        return result.flip();
    }

    public int createDescriptorPool(VkDescriptorPoolCreateInfo createInfo, LongBuffer handleBuffer) {
        return vkCreateDescriptorPool(vkDevice, createInfo, null, handleBuffer);
    }

    public int createPipelineLayout(VkPipelineLayoutCreateInfo createInfo, LongBuffer handleBuffer) {
        return vkCreatePipelineLayout(vkDevice, createInfo, null, handleBuffer);
    }

    public int createGraphicsPipeline(long pipelineCache, VkGraphicsPipelineCreateInfo.Buffer createInfo, LongBuffer handleBuffer) {
        return vkCreateGraphicsPipelines(vkDevice, pipelineCache, createInfo, null, handleBuffer);
    }

    public int createComputePipeline(long pipelineCache, VkComputePipelineCreateInfo.Buffer createInfo, LongBuffer handleBuffer) {
        return vkCreateComputePipelines(vkDevice, pipelineCache, createInfo, null, handleBuffer);
    }

    public int createSampler(VkSamplerCreateInfo createInfo, LongBuffer handleBuffer) {
        return vkCreateSampler(vkDevice, createInfo, null, handleBuffer);
    }

    public int createDescriptorSetLayout(VkDescriptorSetLayoutCreateInfo createInfo, LongBuffer handleBuffer) {
        return vkCreateDescriptorSetLayout(vkDevice, createInfo, null, handleBuffer);
    }

    public int createCommandPool(VkCommandPoolCreateInfo createInfo, LongBuffer handleBuffer) {
        return vkCreateCommandPool(vkDevice, createInfo, null, handleBuffer);
    }

    public int allocateCommandBuffers(VkCommandBufferAllocateInfo createInfo, PointerBuffer pointerBuffer) {
        return vkAllocateCommandBuffers(vkDevice, createInfo, pointerBuffer);
    }

    public int allocateDescriptorSets(VkDescriptorSetAllocateInfo createInfo, LongBuffer handleBuffer) {
        return vkAllocateDescriptorSets(vkDevice, createInfo, handleBuffer);
    }

    public void updateDescriptorSets(VkWriteDescriptorSet.Buffer buffer) {
        vkUpdateDescriptorSets(vkDevice, buffer, null);
    }

    public int createImageView(VkImageViewCreateInfo createInfo, LongBuffer handleBuffer) {
        return vkCreateImageView(vkDevice, createInfo, null, handleBuffer);
    }

    public VkCommandBuffer createCommandBuffer(PointerBuffer commandBuffer) {
        return new VkCommandBuffer(commandBuffer.get(0), vkDevice);
    }

    public void setObjectName(VkDebugUtilsObjectNameInfoEXT nameInfo) {
        vkSetDebugUtilsObjectNameEXT(vkDevice, nameInfo);
    }

    public int getFaultInfo(VkDeviceFaultCountsEXT faultCounts, VkDeviceFaultInfoEXT faultInfo) {
        return vkGetDeviceFaultInfoEXT(vkDevice, faultCounts, faultInfo);
    }

    private Set<String> getAllExtensions(PhysicalDevice physicalDevice) {
        Set<String> extensions = new HashSet<>();
        try(MemoryStack stack = MemoryStack.stackPush()) {
            for(VkExtensionProperties properties : physicalDevice.getVkDeviceExtensions()) {
                String name = properties.extensionNameString();
                extensions.add(name);
                Logger.info("Found supported extension: [{}]", name);
            }
        }
        return extensions;
    }

    public void cleanup() {
        Logger.debug("Destroying Device");
        vkDestroyDevice(vkDevice, null);
    }

    VkDevice getVkDevice() {
        return vkDevice;
    }
}
