package net.ice.curio.library.glfw;

import net.ice.curio.config.WindowConfig;
import net.ice.curio.library.glfw.enums.GLFWPlatform;

import static net.ice.curio.system.SystemInfo.getOSType;

@Deprecated
public class GLFWWindowProperties {

    private String title = "Untitled";
    private GLFWPlatform glfwPlatform;

    public GLFWWindowProperties() {
        this.glfwPlatform = getPlatform();
    }

    private GLFWPlatform getPlatform() {
        switch(getOSType()) {

            case WINDOWS -> {
                return GLFWPlatform.WIN32;
            }

            case MAC -> {
                return GLFWPlatform.COCOA;
            }

            case LINUX -> {
                if(!WindowConfig.shouldForceWayland()) {
                    return GLFWPlatform.WAYLAND;
                } else {
                    return GLFWPlatform.X11;
                }
            }

            case null, default -> {
                return GLFWPlatform.ANY;
            }
        }
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public GLFWPlatform getGlfwPlatform() {
        return glfwPlatform;
    }

}
