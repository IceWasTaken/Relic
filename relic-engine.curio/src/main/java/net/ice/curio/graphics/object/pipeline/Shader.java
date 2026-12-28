package net.ice.curio.graphics.object.pipeline;

import net.ice.curio.graphics.GraphicsContext;
import org.tinylog.Logger;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public abstract class Shader {

	public static final int SHADER_STAGE_VERTEX = 1;
	public static final int SHADER_STAGE_TESSELLATION_CONTROL = 2;
	public static final int SHADER_STAGE_TESSELLATION_EVALUATION = 4;
	public static final int SHADER_STAGE_GEOMETRY = 8;
	public static final int SHADER_STAGE_FRAGMENT = 16;
	public static final int SHADER_STAGE_COMPUTE = 32;

	public static final int SHADER_STAGE_VERT_FRAG = SHADER_STAGE_VERTEX | SHADER_STAGE_FRAGMENT;
	public static final int SHADER_STAGE_VERT_GEOM_FRAG = SHADER_STAGE_VERTEX | SHADER_STAGE_GEOMETRY | SHADER_STAGE_FRAGMENT;
	public static final int SHADER_STAGE_ALL = 63;

	protected final Type type;
	protected final GraphicsContext context;

	public static final Map<String, StringBuilder> imports;

	protected Shader(GraphicsContext context, Type type) {
		this.context = context;
		this.type = type;
	}

	protected abstract String getDirectoryPrefix();

	protected String loadFile(String path) {
		StringBuilder source = new StringBuilder();
		path = "resources/relic/data/rendering/" + getDirectoryPrefix()  + "/shaders/" + path;

		Logger.info("Loading shader: {}", path);
		try(InputStream stream = new FileInputStream(path)) {
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
				String line;
				while ((line = reader.readLine()) != null) {
					if(line.startsWith("@import")) {
						String importName = line.split(" ")[1];
						source.append(imports.get(importName)).append("\n");
					} else {
						source.append(line).append("\n");
					}
				}
			}
		} catch (Exception exception) {
			Logger.error("Error while loading shader: {}", exception);
		}

		return source.toString();
	}

	protected static Type getShaderTypeFromFileExtension(String fileName) {
		if(fileName.endsWith("vert")) {
			return Type.VERTEX;
		} else if(fileName.endsWith("geom")) {
			return Type.GEOMETRY;
		} else if(fileName.endsWith("frag")) {
			return Type.FRAGMENT;
		} else if(fileName.endsWith("comp")) {
			return Type.COMPUTE;
		} else if(fileName.endsWith("spv")) {
			return Type.SPV;
		}

		throw new RuntimeException("gfdghfdshsdfg");
	}

	private static Map<String, StringBuilder> loadImports() {
		String path = "resources/relic/data/rendering/imports.glsl";
		Map<String, StringBuilder> imports = new HashMap<>();
		try(InputStream stream = new FileInputStream(path)) {
			try(BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
				String line;
				String name = null;
				StringBuilder source = null;
				while((line = reader.readLine()) != null) {
					if(line.startsWith("struct")) {
						name = line.split(" ")[1];
						source = new StringBuilder();
					}

					if(source != null && name != null) {
						source.append(line).append("\n");
						if(line.contains("}")) {
							imports.put(name, source);
						}
					}
				}
			}
		} catch(IOException e) {
			Logger.error(e);
		}

		return imports;
	}

	public Type getType() {
		return type;
	}

	public enum Type {
		VERTEX,
		FRAGMENT,
		GEOMETRY,
		COMPUTE,
		SPV
	}

	static {
		imports = loadImports();
	}
}
