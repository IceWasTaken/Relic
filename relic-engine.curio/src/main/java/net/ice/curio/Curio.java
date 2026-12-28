package net.ice.curio;

import net.ice.curio.graphics.GraphicsContext;
import net.ice.curio.graphics.VRInstance;
import net.ice.curio.window.Window;
import net.ice.heirloom.application.Application;
import net.ice.heirloom.application.ApplicationProperties;

public class Curio {

    public static final int FLAG_ENABLE_VR = 1;

    private static long curioFlags = 0;

    private final Window window;
    private final VRInstance vrInstance;
    private final GraphicsContext graphicsContext;
    private final Application application;

    public Curio(Application application, GraphicsContext.Backend backend) {
        this.application = application;

        this.window = Window.getWindowContext(this);

        if((curioFlags & FLAG_ENABLE_VR) != 0) {
            vrInstance = VRInstance.getInstance(this);
        } else {
            vrInstance = null;
        }

        this.graphicsContext = GraphicsContext.getInstance(this, backend);
    }

    public void init() {
        window.init();
        graphicsContext.init();
    }

    public static void preInitFlag(int flag) {
        curioFlags |= flag;
    }

    public Window getWindow() {
        return window;
    }

    public GraphicsContext getGraphicsContext() {
        return graphicsContext;
    }

    public ApplicationProperties getApplicationProperties() {
        return application.getProperties();
    }
}
