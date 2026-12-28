package net.ice.curio.library.vulkan.object;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.object.pipeline.Shader;
import net.ice.curio.library.shaderc.ShaderCompiler;
import net.ice.curio.library.vulkan.VulkanContext;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkDebugUtilsObjectNameInfoEXT;
import org.lwjgl.vulkan.VkShaderModuleCreateInfo;
import org.tinylog.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.LongBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static net.ice.curio.library.vulkan.utils.VulkanUtils.checkVulkan;
import static org.lwjgl.util.shaderc.Shaderc.*;
import static org.lwjgl.vulkan.EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT;
import static org.lwjgl.vulkan.EXTDebugUtils.vkSetDebugUtilsObjectNameEXT;
import static org.lwjgl.vulkan.VK10.*;

public class VkShader extends Shader {

	private final long handle;

	public VkShader(VulkanContext context, Type type, String spvFile) {
		super(context, type);

		try(MemoryStack stack = MemoryStack.stackPush()) {
			byte[] fileBytes = Files.readAllBytes(new File(spvFile).toPath());

			VkShaderModuleCreateInfo moduleCreateInfo = VkShaderModuleCreateInfo.calloc(stack)
					.sType$Default()
					.pCode(stack.malloc(fileBytes.length).put(fileBytes).flip());

			LongBuffer handle = stack.mallocLong(1);

			checkVulkan(
					vkCreateShaderModule(
							((VulkanContext) context).getDevice().getVkDevice(),
							moduleCreateInfo,
							null,
							handle
					),
					"Failed to create shader module"
			);

			this.handle = handle.get(0);

			VkDebugUtilsObjectNameInfoEXT nameInfo = VkDebugUtilsObjectNameInfoEXT.calloc(stack)
					.sType(VK_STRUCTURE_TYPE_DEBUG_UTILS_OBJECT_NAME_INFO_EXT)
					.objectType(VK_OBJECT_TYPE_SHADER_MODULE)
					.objectHandle(this.handle)
					.pObjectName(stack.UTF8(spvFile));

			context.getDevice().setObjectName(nameInfo);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public static List<VkShader> loadProgram(VulkanContext context, String path) {
		List<VkShader> programs = new ArrayList<>();

		Path dir = Paths.get("resources/relic/data/rendering/vulkan/shaders/" + path + "/");

		try(Stream<Path> stream = Files.list(dir)) {
			stream.forEach(file -> {
				Type type = getShaderTypeFromFileExtension(file.toFile().getName());
				if(context.getCurio().getApplicationProperties().hasArgument("shader-recompile")) {
					if(type != Type.SPV) {
						context.shaderCompiler.compileIf(
								"resources/relic/data/rendering/vulkan/shaders/" + path + "/" + file.toFile().getName(),
								getShaderCShaderType(type),
								ShaderCompiler.CHANGED
						);
					}
				}
				if(type != Type.SPV) {
					programs.add(new VkShader(context, type, "resources/relic/data/rendering/vulkan/shaders/" + path + "/" + file.getFileName().toString() + ".spv"));
				}
			});
		} catch(IOException e) {
			Logger.error("[VkShader]: Failed to read shader program: {}", e);
		}

		return programs;
	}

	public void cleanup(VulkanContext context) {
		vkDestroyShaderModule(context.getDevice().getVkDevice(), handle, null);
	}

	private static int getShaderCShaderType(Type type) {
		return switch(type) {
			case VERTEX -> shaderc_glsl_vertex_shader;
			case FRAGMENT -> shaderc_glsl_fragment_shader;
			case GEOMETRY -> shaderc_glsl_geometry_shader;
			case COMPUTE -> shaderc_glsl_compute_shader;
			case SPV -> 0;
		};
	}

	long getHandle() {
		return handle;
	}

	@Override
	protected String getDirectoryPrefix() {
		return "vulkan";
	}
}
