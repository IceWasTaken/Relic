package net.ice.curio.library.vulkan.object.structure;

import net.ice.curio.library.vulkan.object.structure.struct.VulkanStruct;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures;
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures2;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan11Features;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan12Features;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan13Features;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan14Features;

import static org.lwjgl.vulkan.VK11.VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_FEATURES_2;
import static org.lwjgl.vulkan.VK12.VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_1_FEATURES;
import static org.lwjgl.vulkan.VK12.VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_2_FEATURES;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_3_FEATURES;
import static org.lwjgl.vulkan.VK14.VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_4_FEATURES;

//made while trying to think of some way to have parity between vulkan and opengl
//doubt i'll be doing this for every single struct

//^ guess i lied lmao
public class PhysicalDeviceFeatures implements VulkanStruct<VkPhysicalDeviceFeatures2> {

	private PhysicalDeviceFeatures1 features1 = new PhysicalDeviceFeatures1();
	private PhysicalDeviceFeatures11 features11 = new PhysicalDeviceFeatures11();
	private PhysicalDeviceFeatures12 features12 = new PhysicalDeviceFeatures12();
	private PhysicalDeviceFeatures13 features13 = new PhysicalDeviceFeatures13();
	private PhysicalDeviceFeatures14 features14 = new PhysicalDeviceFeatures14();

	private long pNext;

	public PhysicalDeviceFeatures1 features() {
		return features1;
	}

	public PhysicalDeviceFeatures11 features11() {
		return features11;
	}

	public PhysicalDeviceFeatures12 features12() {
		return features12;
	}

	public PhysicalDeviceFeatures13 features13() {
		return features13;
	}

	public PhysicalDeviceFeatures14 features14() {
		return features14;
	}

	public void pNext(long pNext) {
		this.pNext = pNext;
	}

	@Override
	public VkPhysicalDeviceFeatures2 createStruct(MemoryStack stack) {
		long features14;
		if(pNext != 0) {
			features14 = this.features14.createStruct(stack).pNext(pNext).address();
		} else {
			features14 = this.features14.createStruct(stack).address();
		}

		long features13 = this.features13.createStruct(stack).pNext(features14).address();
		long features12 = this.features12.createStruct(stack).pNext(features13).address();
		long features11 = this.features11.createStruct(stack).pNext(features12).address();

		return VkPhysicalDeviceFeatures2
				.calloc(stack)
				.sType(VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_FEATURES_2)
				.features(features1.createStruct(stack))
				.pNext(features11);
	}


	public static class PhysicalDeviceFeatures1 implements VulkanStruct<VkPhysicalDeviceFeatures> {

		private boolean robustBufferAccess = false;
		private boolean fullDrawIndexUint32 = false;
		private boolean imageCubeArray = false;
		private boolean independentBlend = false;
		private boolean geometryShader = false;
		private boolean tessellationShader = false;
		private boolean sampleRateShading = false;
		private boolean dualSrcBlend = false;
		private boolean logicOp = false;
		private boolean multiDrawIndirect = false;
		private boolean drawIndirectFirstInstance = false;
		private boolean depthClamp = false;
		private boolean depthBiasClamp = false;
		private boolean fillModeNonSolid = false;
		private boolean depthBounds = false;
		private boolean wideLines = false;
		private boolean largePoints = false;
		private boolean alphaToOne = false;
		private boolean multiViewport = false;
		private boolean samplerAnisotropy = false;
		private boolean textureCompressionETC2 = false;
		private boolean textureCompressionASTC_LDR = false;
		private boolean textureCompressionBC = false;
		private boolean occlusionQueryPrecise = false;
		private boolean pipelineStatisticsQuery = false;
		private boolean vertexPipelineStoresAndAtomics = false;
		private boolean fragmentStoresAndAtomics = false;
		private boolean shaderTessellationAndGeometryPointSize = false;
		private boolean shaderImageGatherExtended = false;
		private boolean shaderStorageImageExtendedFormats = false;
		private boolean shaderStorageImageMultisample = false;
		private boolean shaderStorageImageReadWithoutFormat = false;
		private boolean shaderStorageImageWriteWithoutFormat = false;
		private boolean shaderUniformBufferArrayDynamicIndexing = false;
		private boolean shaderSampledImageArrayDynamicIndexing = false;
		private boolean shaderStorageBufferArrayDynamicIndexing = false;
		private boolean shaderStorageImageArrayDynamicIndexing = false;
		private boolean shaderClipDistance = false;
		private boolean shaderCullDistance = false;
		private boolean shaderFloat64 = false;
		private boolean shaderInt64 = false;
		private boolean shaderInt16 = false;
		private boolean shaderResourceResidency = false;
		private boolean shaderResourceMinLod = false;
		private boolean sparseBinding = false;
		private boolean sparseResidencyBuffer = false;
		private boolean sparseResidencyImage2D = false;
		private boolean sparseResidencyImage3D = false;
		private boolean sparseResidency2Samples = false;
		private boolean sparseResidency4Samples = false;
		private boolean sparseResidency8Samples = false;
		private boolean sparseResidency16Samples = false;
		private boolean sparseResidencyAliased = false;
		private boolean variableMultisampleRate = false;
		private boolean inheritedQueries = false;

		public PhysicalDeviceFeatures1 robustBufferAccess() {
			this.robustBufferAccess = true;
			return this;
		}

		public PhysicalDeviceFeatures1 fullDrawIndexUint32() {
			this.fullDrawIndexUint32 = true;
			return this;
		}

		public PhysicalDeviceFeatures1 imageCubeArray() {
			this.imageCubeArray = true;
			return this;
		}

		public PhysicalDeviceFeatures1 independentBlend() {
			this.independentBlend = true;
			return this;
		}

		public PhysicalDeviceFeatures1 geometryShader() {
			this.geometryShader = true;
			return this;
		}

		public PhysicalDeviceFeatures1 tessellationShader() {
			this.tessellationShader = true;
			return this;
		}

		public PhysicalDeviceFeatures1 sampleRateShading() {
			this.sampleRateShading = true;
			return this;
		}

		public PhysicalDeviceFeatures1 dualSrcBlend() {
			this.dualSrcBlend = true;
			return this;
		}

		public PhysicalDeviceFeatures1 logicOp() {
			this.logicOp = true;
			return this;
		}

		public PhysicalDeviceFeatures1 multiDrawIndirect() {
			this.multiDrawIndirect = true;
			return this;
		}

		public PhysicalDeviceFeatures1 drawIndirectFirstInstance() {
			this.drawIndirectFirstInstance = true;
			return this;
		}

		public PhysicalDeviceFeatures1 depthClamp() {
			this.depthClamp = true;
			return this;
		}

		public PhysicalDeviceFeatures1 depthBiasClamp() {
			this.depthBiasClamp = true;
			return this;
		}

		public PhysicalDeviceFeatures1 fillModeNonSolid() {
			this.fillModeNonSolid = true;
			return this;
		}

		public PhysicalDeviceFeatures1 depthBounds() {
			this.depthBounds = true;
			return this;
		}

		public PhysicalDeviceFeatures1 wideLines() {
			this.wideLines = true;
			return this;
		}

		public PhysicalDeviceFeatures1 largePoints() {
			this.largePoints = true;
			return this;
		}

		public PhysicalDeviceFeatures1 alphaToOne() {
			this.alphaToOne = true;
			return this;
		}

		public PhysicalDeviceFeatures1 multiViewport() {
			this.multiViewport = true;
			return this;
		}

		public PhysicalDeviceFeatures1 samplerAnisotropy() {
			this.samplerAnisotropy = true;
			return this;
		}

		public PhysicalDeviceFeatures1 textureCompressionETC2() {
			this.textureCompressionETC2 = true;
			return this;
		}

		public PhysicalDeviceFeatures1 textureCompressionASTC_LDR() {
			this.textureCompressionASTC_LDR = true;
			return this;
		}

		public PhysicalDeviceFeatures1 textureCompressionBC() {
			this.textureCompressionBC = true;
			return this;
		}

		public PhysicalDeviceFeatures1 occlusionQueryPrecise() {
			this.occlusionQueryPrecise = true;
			return this;
		}

		public PhysicalDeviceFeatures1 pipelineStatisticsQuery() {
			this.pipelineStatisticsQuery = true;
			return this;
		}

		public PhysicalDeviceFeatures1 vertexPipelineStoresAndAtomics() {
			this.vertexPipelineStoresAndAtomics = true;
			return this;
		}

		public PhysicalDeviceFeatures1 fragmentStoresAndAtomics() {
			this.fragmentStoresAndAtomics = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderTessellationAndGeometryPointSize() {
			this.shaderTessellationAndGeometryPointSize = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderImageGatherExtended() {
			this.shaderImageGatherExtended = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderStorageImageExtendedFormats() {
			this.shaderStorageImageExtendedFormats = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderStorageImageMultisample() {
			this.shaderStorageImageMultisample = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderStorageImageReadWithoutFormat() {
			this.shaderStorageImageReadWithoutFormat = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderStorageImageWriteWithoutFormat() {
			this.shaderStorageImageWriteWithoutFormat = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderUniformBufferArrayDynamicIndexing() {
			this.shaderUniformBufferArrayDynamicIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderSampledImageArrayDynamicIndexing() {
			this.shaderSampledImageArrayDynamicIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderStorageBufferArrayDynamicIndexing() {
			this.shaderStorageBufferArrayDynamicIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderStorageImageArrayDynamicIndexing() {
			this.shaderStorageImageArrayDynamicIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderClipDistance() {
			this.shaderClipDistance = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderCullDistance() {
			this.shaderCullDistance = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderFloat64() {
			this.shaderFloat64 = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderInt64() {
			this.shaderInt64 = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderInt16() {
			this.shaderInt16 = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderResourceResidency() {
			this.shaderResourceResidency = true;
			return this;
		}

		public PhysicalDeviceFeatures1 shaderResourceMinLod() {
			this.shaderResourceMinLod = true;
			return this;
		}

		public PhysicalDeviceFeatures1 sparseBinding() {
			this.sparseBinding = true;
			return this;
		}

		public PhysicalDeviceFeatures1 sparseResidencyBuffer() {
			this.sparseResidencyBuffer = true;
			return this;
		}

		public PhysicalDeviceFeatures1 sparseResidencyImage2D() {
			this.sparseResidencyImage2D = true;
			return this;
		}

		public PhysicalDeviceFeatures1 sparseResidencyImage3D() {
			this.sparseResidencyImage3D = true;
			return this;
		}

		public PhysicalDeviceFeatures1 sparseResidency2Samples() {
			this.sparseResidency2Samples = true;
			return this;
		}

		public PhysicalDeviceFeatures1 sparseResidency4Samples() {
			this.sparseResidency4Samples = true;
			return this;
		}

		public PhysicalDeviceFeatures1 sparseResidency8Samples() {
			this.sparseResidency8Samples = true;
			return this;
		}

		public PhysicalDeviceFeatures1 sparseResidency16Samples() {
			this.sparseResidency16Samples = true;
			return this;
		}

		public PhysicalDeviceFeatures1 sparseResidencyAliased() {
			this.sparseResidencyAliased = true;
			return this;
		}

		public PhysicalDeviceFeatures1 variableMultisampleRate() {
			this.variableMultisampleRate = true;
			return this;
		}

		public PhysicalDeviceFeatures1 inheritedQueries() {
			this.inheritedQueries = true;
			return this;
		}

		@Override
		public VkPhysicalDeviceFeatures createStruct(MemoryStack stack) {
			return VkPhysicalDeviceFeatures.calloc(stack)
					.robustBufferAccess(robustBufferAccess)
					.fullDrawIndexUint32(fullDrawIndexUint32)
					.imageCubeArray(imageCubeArray)
					.independentBlend(independentBlend)
					.geometryShader(geometryShader)
					.tessellationShader(tessellationShader)
					.sampleRateShading(sampleRateShading)
					.dualSrcBlend(dualSrcBlend)
					.logicOp(logicOp)
					.multiDrawIndirect(multiDrawIndirect)
					.drawIndirectFirstInstance(drawIndirectFirstInstance)
					.depthClamp(depthClamp)
					.depthBiasClamp(depthBiasClamp)
					.fillModeNonSolid(fillModeNonSolid)
					.depthBounds(depthBounds)
					.wideLines(wideLines)
					.largePoints(largePoints)
					.alphaToOne(alphaToOne)
					.multiViewport(multiViewport)
					.textureCompressionETC2(textureCompressionETC2)
					.textureCompressionASTC_LDR(textureCompressionASTC_LDR)
					.textureCompressionBC(textureCompressionBC)
					.occlusionQueryPrecise(occlusionQueryPrecise)
					.pipelineStatisticsQuery(pipelineStatisticsQuery)
					.vertexPipelineStoresAndAtomics(vertexPipelineStoresAndAtomics)
					.fragmentStoresAndAtomics(fragmentStoresAndAtomics)
					.shaderTessellationAndGeometryPointSize(shaderTessellationAndGeometryPointSize)
					.shaderImageGatherExtended(shaderImageGatherExtended)
					.shaderStorageImageExtendedFormats(shaderStorageImageExtendedFormats)
					.shaderStorageImageMultisample(shaderStorageImageMultisample)
					.shaderStorageImageReadWithoutFormat(shaderStorageImageReadWithoutFormat)
					.shaderStorageImageWriteWithoutFormat(shaderStorageImageWriteWithoutFormat)
					.shaderUniformBufferArrayDynamicIndexing(shaderUniformBufferArrayDynamicIndexing)
					.shaderSampledImageArrayDynamicIndexing(shaderSampledImageArrayDynamicIndexing)
					.shaderStorageBufferArrayDynamicIndexing(shaderStorageBufferArrayDynamicIndexing)
					.shaderStorageImageArrayDynamicIndexing(shaderStorageImageArrayDynamicIndexing)
					.shaderClipDistance(shaderClipDistance)
					.shaderCullDistance(shaderCullDistance)
					.shaderFloat64(shaderFloat64)
					.shaderInt64(shaderInt64)
					.shaderInt16(shaderInt16)
					.shaderResourceResidency(shaderResourceResidency)
					.shaderResourceMinLod(shaderResourceMinLod)
					.sparseBinding(sparseBinding)
					.sparseResidencyBuffer(sparseResidencyBuffer)
					.sparseResidencyImage2D(sparseResidencyImage2D)
					.samplerAnisotropy(samplerAnisotropy)
					.textureCompressionETC2(textureCompressionETC2)
					.textureCompressionASTC_LDR(textureCompressionASTC_LDR)
					.textureCompressionBC(textureCompressionBC)
					.occlusionQueryPrecise(occlusionQueryPrecise)
					.sparseBinding(sparseBinding)
					.sparseResidencyBuffer(sparseResidencyBuffer)
					.sparseResidencyImage2D(sparseResidencyImage2D)
					.sparseResidencyImage3D(sparseResidencyImage3D)
					.sparseResidency2Samples(sparseResidency2Samples)
					.sparseResidency4Samples(sparseResidency4Samples)
					.sparseResidency8Samples(sparseResidency8Samples)
					.sparseResidency16Samples(sparseResidency16Samples)
					.sparseResidencyAliased(sparseResidencyAliased)
					.variableMultisampleRate(variableMultisampleRate)
					.inheritedQueries(inheritedQueries);
		}
	}

	public static class PhysicalDeviceFeatures11 implements VulkanStruct<VkPhysicalDeviceVulkan11Features> {

		public static final int S_TYPE = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_1_FEATURES;

		private boolean storageBuffer16BitAccess = false;
		private boolean uniformAndStorageBuffer16BitAccess = false;
		private boolean storagePushConstant16 = false;
		private boolean storageInputOutput16 = false;
		private boolean multiview = false;
		private boolean multiviewGeometryShader = false;
		private boolean multiviewTessellationShader = false;
		private boolean variablePointersStorageBuffer = false;
		private boolean variablePointers = false;
		private boolean protectedMemory = false;
		private boolean samplerYcbcrConversion = false;
		private boolean shaderDrawParameters = false;

		public PhysicalDeviceFeatures11 storageBuffer16BitAccess() {
			this.storageBuffer16BitAccess = true;
			return this;
		}

		public PhysicalDeviceFeatures11 uniformAndStorageBuffer16BitAccess() {
			this.uniformAndStorageBuffer16BitAccess = true;
			return this;
		}

		public PhysicalDeviceFeatures11 storagePushConstant16() {
			this.storagePushConstant16 = true;
			return this;
		}

		public PhysicalDeviceFeatures11 storageInputOutput16() {
			this.storageInputOutput16 = true;
			return this;
		}

		public PhysicalDeviceFeatures11 multiview() {
			this.multiview = true;
			return this;
		}

		public PhysicalDeviceFeatures11 multiviewGeometryShader() {
			this.multiviewGeometryShader = true;
			return this;
		}

		public PhysicalDeviceFeatures11 multiviewTessellationShader() {
			this.multiviewTessellationShader = true;
			return this;
		}

		public PhysicalDeviceFeatures11 variablePointersStorageBuffer() {
			this.variablePointersStorageBuffer = true;
			return this;
		}

		public PhysicalDeviceFeatures11 variablePointers() {
			this.variablePointers = true;
			return this;
		}

		public PhysicalDeviceFeatures11 protectedMemory() {
			this.protectedMemory = true;
			return this;
		}

		public PhysicalDeviceFeatures11 samplerYcbcrConversion() {
			this.samplerYcbcrConversion = true;
			return this;
		}

		public PhysicalDeviceFeatures11 shaderDrawParameters() {
			this.shaderDrawParameters = true;
			return this;
		}


		@Override
		public VkPhysicalDeviceVulkan11Features createStruct(MemoryStack stack) {
			return VkPhysicalDeviceVulkan11Features
					.calloc(stack)
					.sType(S_TYPE)
					.storageBuffer16BitAccess(storageBuffer16BitAccess)
					.uniformAndStorageBuffer16BitAccess(uniformAndStorageBuffer16BitAccess)
					.storagePushConstant16(storagePushConstant16)
					.storageInputOutput16(storageInputOutput16)
					.multiview(multiview)
					.multiviewGeometryShader(multiviewGeometryShader)
					.multiviewTessellationShader(multiviewTessellationShader)
					.variablePointersStorageBuffer(variablePointersStorageBuffer)
					.variablePointers(variablePointers)
					.protectedMemory(protectedMemory)
					.samplerYcbcrConversion(samplerYcbcrConversion)
					.shaderDrawParameters(shaderDrawParameters);

		}
	}

	public static class PhysicalDeviceFeatures12 implements VulkanStruct<VkPhysicalDeviceVulkan12Features> {

		public static final int S_TYPE = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_2_FEATURES;

		private boolean samplerMirrorClampToEdge = false;
		private boolean drawIndirectCount = false;
		private boolean storageBuffer8BitAccess = false;
		private boolean uniformAndStorageBuffer8BitAccess = false;
		private boolean storagePushConstant8 = false;
		private boolean shaderBufferInt64Atomics = false;
		private boolean shaderSharedInt64Atomics = false;
		private boolean shaderFloat16 = false;
		private boolean shaderInt8 = false;
		private boolean descriptorIndexing = false;
		private boolean shaderInputAttachmentArrayDynamicIndexing = false;
		private boolean shaderUniformTexelBufferArrayDynamicIndexing = false;
		private boolean shaderStorageTexelBufferArrayDynamicIndexing = false;
		private boolean shaderUniformBufferArrayNonUniformIndexing = false;
		private boolean shaderSampledImageArrayNonUniformIndexing = false;
		private boolean shaderStorageBufferArrayNonUniformIndexing = false;
		private boolean shaderStorageImageArrayNonUniformIndexing = false;
		private boolean shaderInputAttachmentArrayNonUniformIndexing = false;
		private boolean shaderUniformTexelBufferArrayNonUniformIndexing = false;
		private boolean shaderStorageTexelBufferArrayNonUniformIndexing = false;
		private boolean descriptorBindingUniformBufferUpdateAfterBind = false;
		private boolean descriptorBindingSampledImageUpdateAfterBind = false;
		private boolean descriptorBindingStorageImageUpdateAfterBind = false;
		private boolean descriptorBindingStorageBufferUpdateAfterBind = false;
		private boolean descriptorBindingUniformTexelBufferUpdateAfterBind = false;
		private boolean descriptorBindingStorageTexelBufferUpdateAfterBind = false;
		private boolean descriptorBindingUpdateUnusedWhilePending = false;
		private boolean descriptorBindingPartiallyBound = false;
		private boolean descriptorBindingVariableDescriptorCount = false;
		private boolean runtimeDescriptorArray = false;
		private boolean samplerFilterMinmax = false;
		private boolean scalarBlockLayout = false;
		private boolean imagelessFramebuffer = false;
		private boolean uniformBufferStandardLayout = false;
		private boolean shaderSubgroupExtendedTypes = false;
		private boolean separateDepthStencilLayouts = false;
		private boolean hostQueryReset = false;
		private boolean timelineSemaphore = false;
		private boolean bufferDeviceAddress = false;
		private boolean bufferDeviceAddressCaptureReplay = false;
		private boolean bufferDeviceAddressMultiDevice = false;
		private boolean vulkanMemoryModel = false;
		private boolean vulkanMemoryModelDeviceScope = false;
		private boolean vulkanMemoryModelAvailabilityVisibilityChains = false;
		private boolean shaderOutputViewportIndex = false;
		private boolean shaderOutputLayer = false;
		private boolean subgroupBroadcastDynamicId = false;

		public PhysicalDeviceFeatures12 samplerMirrorClampToEdge() {
			this.samplerMirrorClampToEdge = true;
			return this;
		}

		public PhysicalDeviceFeatures12 drawIndirectCount() {
			this.drawIndirectCount = true;
			return this;
		}

		public PhysicalDeviceFeatures12 storageBuffer8BitAccess() {
			this.storageBuffer8BitAccess = true;
			return this;
		}

		public PhysicalDeviceFeatures12 uniformAndStorageBuffer8BitAccess() {
			this.uniformAndStorageBuffer8BitAccess = true;
			return this;
		}

		public PhysicalDeviceFeatures12 storagePushConstant8() {
			this.storagePushConstant8 = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderBufferInt64Atomics() {
			this.shaderBufferInt64Atomics = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderSharedInt64Atomics() {
			this.shaderSharedInt64Atomics = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderFloat16() {
			this.shaderFloat16 = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderInt8() {
			this.shaderInt8 = true;
			return this;
		}

		public PhysicalDeviceFeatures12 descriptorIndexing() {
			this.descriptorIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderInputAttachmentArrayDynamicIndexing() {
			this.shaderInputAttachmentArrayDynamicIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderUniformTexelBufferArrayDynamicIndexing() {
			this.shaderUniformTexelBufferArrayDynamicIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderStorageTexelBufferArrayDynamicIndexing() {
			this.shaderStorageTexelBufferArrayDynamicIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderUniformBufferArrayNonUniformIndexing() {
			this.shaderUniformBufferArrayNonUniformIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderSampledImageArrayNonUniformIndexing() {
			this.shaderSampledImageArrayNonUniformIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderStorageBufferArrayNonUniformIndexing() {
			this.shaderStorageBufferArrayNonUniformIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderStorageImageArrayNonUniformIndexing() {
			this.shaderStorageImageArrayNonUniformIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderInputAttachmentArrayNonUniformIndexing() {
			this.shaderInputAttachmentArrayNonUniformIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderUniformTexelBufferArrayNonUniformIndexing() {
			this.shaderUniformTexelBufferArrayNonUniformIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderStorageTexelBufferArrayNonUniformIndexing() {
			this.shaderStorageTexelBufferArrayNonUniformIndexing = true;
			return this;
		}

		public PhysicalDeviceFeatures12 descriptorBindingUniformBufferUpdateAfterBind() {
			this.descriptorBindingUniformBufferUpdateAfterBind = true;
			return this;
		}

		public PhysicalDeviceFeatures12 descriptorBindingSampledImageUpdateAfterBind() {
			this.descriptorBindingSampledImageUpdateAfterBind = true;
			return this;
		}

		public PhysicalDeviceFeatures12 descriptorBindingStorageImageUpdateAfterBind() {
			this.descriptorBindingStorageImageUpdateAfterBind = true;
			return this;
		}

		public PhysicalDeviceFeatures12 descriptorBindingStorageBufferUpdateAfterBind() {
			this.descriptorBindingStorageBufferUpdateAfterBind = true;
			return this;
		}

		public PhysicalDeviceFeatures12 descriptorBindingUniformTexelBufferUpdateAfterBind() {
			this.descriptorBindingUniformTexelBufferUpdateAfterBind = true;
			return this;
		}

		public PhysicalDeviceFeatures12 descriptorBindingStorageTexelBufferUpdateAfterBind() {
			this.descriptorBindingStorageTexelBufferUpdateAfterBind = true;
			return this;
		}

		public PhysicalDeviceFeatures12 descriptorBindingUpdateUnusedWhilePending() {
			this.descriptorBindingUpdateUnusedWhilePending = true;
			return this;
		}

		public PhysicalDeviceFeatures12 descriptorBindingPartiallyBound() {
			this.descriptorBindingPartiallyBound = true;
			return this;
		}

		public PhysicalDeviceFeatures12 descriptorBindingVariableDescriptorCount() {
			this.descriptorBindingVariableDescriptorCount = true;
			return this;
		}

		public PhysicalDeviceFeatures12 runtimeDescriptorArray() {
			this.runtimeDescriptorArray = true;
			return this;
		}

		public PhysicalDeviceFeatures12 samplerFilterMinmax() {
			this.samplerFilterMinmax = true;
			return this;
		}

		public PhysicalDeviceFeatures12 scalarBlockLayout() {
			this.scalarBlockLayout = true;
			return this;
		}

		public PhysicalDeviceFeatures12 imagelessFramebuffer() {
			this.imagelessFramebuffer = true;
			return this;
		}

		public PhysicalDeviceFeatures12 uniformBufferStandardLayout() {
			this.uniformBufferStandardLayout = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderSubgroupExtendedTypes() {
			this.shaderSubgroupExtendedTypes = true;
			return this;
		}

		public PhysicalDeviceFeatures12 separateDepthStencilLayouts() {
			this.separateDepthStencilLayouts = true;
			return this;
		}

		public PhysicalDeviceFeatures12 hostQueryReset() {
			this.hostQueryReset = true;
			return this;
		}

		public PhysicalDeviceFeatures12 timelineSemaphore() {
			this.timelineSemaphore = true;
			return this;
		}

		public PhysicalDeviceFeatures12 bufferDeviceAddress() {
			this.bufferDeviceAddress = true;
			return this;
		}

		public PhysicalDeviceFeatures12 bufferDeviceAddressCaptureReplay() {
			this.bufferDeviceAddressCaptureReplay = true;
			return this;
		}

		public PhysicalDeviceFeatures12 bufferDeviceAddressMultiDevice() {
			this.bufferDeviceAddressMultiDevice = true;
			return this;
		}

		public PhysicalDeviceFeatures12 vulkanMemoryModel() {
			this.vulkanMemoryModel = true;
			return this;
		}

		public PhysicalDeviceFeatures12 vulkanMemoryModelDeviceScope() {
			this.vulkanMemoryModelDeviceScope = true;
			return this;
		}

		public PhysicalDeviceFeatures12 vulkanMemoryModelAvailabilityVisibilityChains() {
			this.vulkanMemoryModelAvailabilityVisibilityChains = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderOutputViewportIndex() {
			this.shaderOutputViewportIndex = true;
			return this;
		}

		public PhysicalDeviceFeatures12 shaderOutputLayer() {
			this.shaderOutputLayer = true;
			return this;
		}

		public PhysicalDeviceFeatures12 subgroupBroadcastDynamicId() {
			this.subgroupBroadcastDynamicId = true;
			return this;
		}

		@Override
		public VkPhysicalDeviceVulkan12Features createStruct(MemoryStack stack) {
			return VkPhysicalDeviceVulkan12Features
					.calloc(stack)
					.sType(S_TYPE)
					.samplerMirrorClampToEdge(samplerMirrorClampToEdge)
					.drawIndirectCount(drawIndirectCount)
					.storageBuffer8BitAccess(storageBuffer8BitAccess)
					.uniformAndStorageBuffer8BitAccess(uniformAndStorageBuffer8BitAccess)
					.storagePushConstant8(storagePushConstant8)
					.shaderBufferInt64Atomics(shaderBufferInt64Atomics)
					.shaderSharedInt64Atomics(shaderSharedInt64Atomics)
					.shaderFloat16(shaderFloat16)
					.shaderInt8(shaderInt8)
					.descriptorIndexing(descriptorIndexing)
					.shaderInputAttachmentArrayDynamicIndexing(shaderInputAttachmentArrayDynamicIndexing)
					.shaderUniformTexelBufferArrayDynamicIndexing(shaderUniformTexelBufferArrayDynamicIndexing)
					.shaderStorageTexelBufferArrayDynamicIndexing(shaderStorageTexelBufferArrayDynamicIndexing)
					.shaderUniformBufferArrayNonUniformIndexing(shaderUniformBufferArrayNonUniformIndexing)
					.shaderSampledImageArrayNonUniformIndexing(shaderSampledImageArrayNonUniformIndexing)
					.shaderStorageBufferArrayNonUniformIndexing(shaderStorageBufferArrayNonUniformIndexing)
					.shaderStorageImageArrayNonUniformIndexing(shaderStorageImageArrayNonUniformIndexing)
					.shaderInputAttachmentArrayNonUniformIndexing(shaderInputAttachmentArrayNonUniformIndexing)
					.shaderUniformTexelBufferArrayNonUniformIndexing(shaderUniformTexelBufferArrayNonUniformIndexing)
					.shaderStorageTexelBufferArrayNonUniformIndexing(shaderStorageTexelBufferArrayNonUniformIndexing)
					.descriptorBindingUniformBufferUpdateAfterBind(descriptorBindingUniformBufferUpdateAfterBind)
					.descriptorBindingSampledImageUpdateAfterBind(descriptorBindingSampledImageUpdateAfterBind)
					.descriptorBindingStorageImageUpdateAfterBind(descriptorBindingStorageImageUpdateAfterBind)
					.descriptorBindingStorageBufferUpdateAfterBind(descriptorBindingStorageBufferUpdateAfterBind)
					.descriptorBindingUniformTexelBufferUpdateAfterBind(descriptorBindingUniformTexelBufferUpdateAfterBind)
					.descriptorBindingStorageTexelBufferUpdateAfterBind(descriptorBindingStorageTexelBufferUpdateAfterBind)
					.descriptorBindingUpdateUnusedWhilePending(descriptorBindingUpdateUnusedWhilePending)
					.descriptorBindingPartiallyBound(descriptorBindingPartiallyBound)
					.descriptorBindingVariableDescriptorCount(descriptorBindingVariableDescriptorCount)
					.runtimeDescriptorArray(runtimeDescriptorArray)
					.samplerFilterMinmax(samplerFilterMinmax)
					.scalarBlockLayout(scalarBlockLayout)
					.imagelessFramebuffer(imagelessFramebuffer)
					.uniformBufferStandardLayout(uniformBufferStandardLayout)
					.shaderSubgroupExtendedTypes(shaderSubgroupExtendedTypes)
					.separateDepthStencilLayouts(separateDepthStencilLayouts)
					.hostQueryReset(hostQueryReset)
					.timelineSemaphore(timelineSemaphore)
					.bufferDeviceAddress(bufferDeviceAddress)
					.bufferDeviceAddressCaptureReplay(bufferDeviceAddressCaptureReplay)
					.bufferDeviceAddressMultiDevice(bufferDeviceAddressMultiDevice)
					.vulkanMemoryModel(vulkanMemoryModel)
					.vulkanMemoryModelDeviceScope(vulkanMemoryModelDeviceScope)
					.vulkanMemoryModelAvailabilityVisibilityChains(vulkanMemoryModelAvailabilityVisibilityChains)
					.shaderOutputViewportIndex(shaderOutputViewportIndex)
					.shaderOutputLayer(shaderOutputLayer)
					.subgroupBroadcastDynamicId(subgroupBroadcastDynamicId);
		}
	}

	public static class PhysicalDeviceFeatures13 implements VulkanStruct<VkPhysicalDeviceVulkan13Features> {

		public static final int S_TYPE = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_3_FEATURES;

		private boolean robustImageAccess = false;
		private boolean inlineUniformBlock = false;
		private boolean descriptorBindingInlineUniformBlockUpdateAfterBind = false;
		private boolean pipelineCreationCacheControl = false;
		private boolean privateData = false;
		private boolean shaderDemoteToHelperInvocation = false;
		private boolean shaderTerminateInvocation = false;
		private boolean subgroupSizeControl = false;
		private boolean computeFullSubgroups = false;
		private boolean synchronization2 = false;
		private boolean textureCompressionASTC_HDR = false;
		private boolean shaderZeroInitializeWorkgroupMemory = false;
		private boolean dynamicRendering = false;
		private boolean shaderIntegerDotProduct = false;
		private boolean maintenance4 = false;

		public PhysicalDeviceFeatures13 robustImageAccess() {
			this.robustImageAccess = true;
			return this;
		}

		public PhysicalDeviceFeatures13 inlineUniformBlock() {
			this.inlineUniformBlock = true;
			return this;
		}

		public PhysicalDeviceFeatures13 descriptorBindingInlineUniformBlockUpdateAfterBind() {
			this.descriptorBindingInlineUniformBlockUpdateAfterBind = true;
			return this;
		}

		public PhysicalDeviceFeatures13 pipelineCreationCacheControl() {
			this.pipelineCreationCacheControl = true;
			return this;
		}

		public PhysicalDeviceFeatures13 privateData() {
			this.privateData = true;
			return this;
		}

		public PhysicalDeviceFeatures13 shaderDemoteToHelperInvocation() {
			this.shaderDemoteToHelperInvocation = true;
			return this;
		}

		public PhysicalDeviceFeatures13 shaderTerminateInvocation() {
			this.shaderTerminateInvocation = true;
			return this;
		}

		public PhysicalDeviceFeatures13 subgroupSizeControl() {
			this.subgroupSizeControl = true;
			return this;
		}

		public PhysicalDeviceFeatures13 computeFullSubgroups() {
			this.computeFullSubgroups = true;
			return this;
		}

		public PhysicalDeviceFeatures13 synchronization2() {
			this.synchronization2 = true;
			return this;
		}

		public PhysicalDeviceFeatures13 textureCompressionASTC_HDR() {
			this.textureCompressionASTC_HDR = true;
			return this;
		}

		public PhysicalDeviceFeatures13 shaderZeroInitializeWorkgroupMemory() {
			this.shaderZeroInitializeWorkgroupMemory = true;
			return this;
		}

		public PhysicalDeviceFeatures13 dynamicRendering() {
			this.dynamicRendering = true;
			return this;
		}

		public PhysicalDeviceFeatures13 shaderIntegerDotProduct() {
			this.shaderIntegerDotProduct = true;
			return this;
		}

		public PhysicalDeviceFeatures13 maintenance4() {
			this.maintenance4 = true;
			return this;
		}

		@Override
		public VkPhysicalDeviceVulkan13Features createStruct(MemoryStack stack) {
			return VkPhysicalDeviceVulkan13Features
					.calloc(stack)
					.sType(S_TYPE)
					.robustImageAccess(robustImageAccess)
					.inlineUniformBlock(inlineUniformBlock)
					.descriptorBindingInlineUniformBlockUpdateAfterBind(descriptorBindingInlineUniformBlockUpdateAfterBind)
					.pipelineCreationCacheControl(pipelineCreationCacheControl)
					.privateData(privateData)
					.shaderDemoteToHelperInvocation(shaderDemoteToHelperInvocation)
					.shaderTerminateInvocation(shaderTerminateInvocation)
					.subgroupSizeControl(subgroupSizeControl)
					.computeFullSubgroups(computeFullSubgroups)
					.synchronization2(synchronization2)
					.textureCompressionASTC_HDR(textureCompressionASTC_HDR)
					.shaderZeroInitializeWorkgroupMemory(shaderZeroInitializeWorkgroupMemory)
					.dynamicRendering(dynamicRendering)
					.shaderIntegerDotProduct(shaderIntegerDotProduct)
					.maintenance4(maintenance4);
		}
	}

	public static class PhysicalDeviceFeatures14 implements VulkanStruct<VkPhysicalDeviceVulkan14Features> {

		public static final int S_TYPE = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_4_FEATURES;

		private boolean globalPriorityQuery = false;
		private boolean shaderSubgroupRotate = false;
		private boolean shaderSubgroupRotateClustered = false;
		private boolean shaderFloatControls2 = false;
		private boolean shaderExpectAssume = false;
		private boolean rectangularLines = false;
		private boolean bresenhamLines = false;
		private boolean smoothLines = false;
		private boolean stippledRectangularLines = false;
		private boolean stippledBresenhamLines = false;
		private boolean stippledSmoothLines = false;
		private boolean vertexAttributeInstanceRateDivisor = false;
		private boolean vertexAttributeInstanceRateZeroDivisor = false;
		private boolean indexTypeUint8 = false;
		private boolean dynamicRenderingLocalRead = false;
		private boolean maintenance5 = false;
		private boolean maintenance6 = false;
		private boolean pipelineProtectedAccess = false;
		private boolean pipelineRobustness = false;
		private boolean hostImageCopy = false;
		private boolean pushDescriptor = false;

		public PhysicalDeviceFeatures14 globalPriorityQuery() {
			this.globalPriorityQuery = true;
			return this;
		}

		public PhysicalDeviceFeatures14 shaderSubgroupRotate() {
			this.shaderSubgroupRotate = true;
			return this;
		}

		public PhysicalDeviceFeatures14 shaderSubgroupRotateClustered() {
			this.shaderSubgroupRotateClustered = true;
			return this;
		}

		public PhysicalDeviceFeatures14 shaderFloatControls2() {
			this.shaderFloatControls2 = true;
			return this;
		}

		public PhysicalDeviceFeatures14 shaderExpectAssume() {
			this.shaderExpectAssume = true;
			return this;
		}

		public PhysicalDeviceFeatures14 rectangularLines() {
			this.rectangularLines = true;
			return this;
		}

		public PhysicalDeviceFeatures14 bresenhamLines() {
			this.bresenhamLines = true;
			return this;
		}

		public PhysicalDeviceFeatures14 smoothLines() {
			this.smoothLines = true;
			return this;
		}

		public PhysicalDeviceFeatures14 stippledRectangularLines() {
			this.stippledRectangularLines = true;
			return this;
		}

		public PhysicalDeviceFeatures14 stippledBresenhamLines() {
			this.stippledBresenhamLines = true;
			return this;
		}

		public PhysicalDeviceFeatures14 stippledSmoothLines() {
			this.stippledSmoothLines = true;
			return this;
		}

		public PhysicalDeviceFeatures14 vertexAttributeInstanceRateDivisor() {
			this.vertexAttributeInstanceRateDivisor = true;
			return this;
		}

		public PhysicalDeviceFeatures14 vertexAttributeInstanceRateZeroDivisor() {
			this.vertexAttributeInstanceRateZeroDivisor = true;
			return this;
		}

		public PhysicalDeviceFeatures14 indexTypeUint8() {
			this.indexTypeUint8 = true;
			return this;
		}

		public PhysicalDeviceFeatures14 dynamicRenderingLocalRead() {
			this.dynamicRenderingLocalRead = true;
			return this;
		}

		public PhysicalDeviceFeatures14 maintenance5() {
			this.maintenance5 = true;
			return this;
		}

		public PhysicalDeviceFeatures14 maintenance6() {
			this.maintenance6 = true;
			return this;
		}

		public PhysicalDeviceFeatures14 pipelineProtectedAccess() {
			this.pipelineProtectedAccess = true;
			return this;
		}

		public PhysicalDeviceFeatures14 pipelineRobustness() {
			this.pipelineRobustness = true;
			return this;
		}

		public PhysicalDeviceFeatures14 hostImageCopy() {
			this.hostImageCopy = true;
			return this;
		}

		public PhysicalDeviceFeatures14 pushDescriptor() {
			this.pushDescriptor = true;
			return this;
		}
		
		@Override
		public VkPhysicalDeviceVulkan14Features createStruct(MemoryStack stack) {
			return VkPhysicalDeviceVulkan14Features
					.calloc(stack)
					.sType(S_TYPE)
					.globalPriorityQuery(globalPriorityQuery)
					.shaderSubgroupRotate(shaderSubgroupRotate)
					.shaderSubgroupRotateClustered(shaderSubgroupRotateClustered)
					.shaderFloatControls2(shaderFloatControls2)
					.shaderExpectAssume(shaderExpectAssume)
					.rectangularLines(rectangularLines)
					.bresenhamLines(bresenhamLines)
					.smoothLines(smoothLines)
					.stippledRectangularLines(stippledRectangularLines)
					.stippledBresenhamLines(stippledBresenhamLines)
					.stippledSmoothLines(stippledSmoothLines)
					.vertexAttributeInstanceRateDivisor(vertexAttributeInstanceRateDivisor)
					.vertexAttributeInstanceRateZeroDivisor(vertexAttributeInstanceRateZeroDivisor)
					.indexTypeUint8(indexTypeUint8)
					.dynamicRenderingLocalRead(dynamicRenderingLocalRead)
					.maintenance5(maintenance5)
					.maintenance6(maintenance6)
					.pipelineProtectedAccess(pipelineProtectedAccess)
					.pipelineRobustness(pipelineRobustness)
					.hostImageCopy(hostImageCopy)
					.pushDescriptor(pushDescriptor);
		}
	}
}
