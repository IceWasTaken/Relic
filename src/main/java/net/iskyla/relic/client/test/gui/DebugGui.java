package net.iskyla.relic.client.test.gui;

import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.type.ImBoolean;
import net.iskyla.curio.input.Input;
import net.iskyla .heirloom.AutoDeque;
import net.iskyla.relic.RelicApplication;
import net.iskyla.relic.core.gui.Gui;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;

import static imgui.ImGui.*;
import static imgui.flag.ImGuiCond.Always;

public class DebugGui implements Gui {

    private RelicApplication application;
    //private GLRenderer glRenderer;
    private ConsoleGui consoleGui;
    private ImageViewer imageViewer;
    private SceneInfoGui sceneInfoGui;
    private ECSGui ecsGui;
    private CommandViewer commandViewer;

    private boolean infoOpen = false;

    private AutoDeque<Float> frameTimes;

    private ImBoolean fileViewerOpen = new ImBoolean(false);
    private ImBoolean postRendering = new ImBoolean(false);


    private int itemSelectedIndex = 0;

    public DebugGui(RelicApplication application) {
        this.application = application;
        this.consoleGui = new ConsoleGui(application);
        this.imageViewer = new ImageViewer(application);
        this.sceneInfoGui = new SceneInfoGui();
        this.ecsGui = new ECSGui(application);
        this.commandViewer = new CommandViewer(application);
        this.frameTimes = new AutoDeque<>(60);

//        if(application.getRenderer() instanceof GLRenderer glRenderer) {
//            this.glRenderer = glRenderer;
//        } else {
//            throw new RuntimeException();
//        }
    }

    @Override
    public void draw(float deltaTime) {
        newFrame();

        setNextWindowPos(0,0, Always);
        debugMenu(deltaTime);

        consoleGui.draw();
        imageViewer.draw();

        if(infoOpen) {
            sceneInfoGui.draw(application.getCurrentScene());
        }
        ecsGui.draw();
        commandViewer.draw();

        endFrame();
        render();
    }


    private void debugMenu(float deltaTime) {
        frameTimes.addFirst(deltaTime);
        if(begin("Debug Menu")) {
            if(deltaTime != 0) {
                text("Frame Rate: " + Math.round(1 / average()));
            } else {
                text("Frame Rate: 0");
            }
            setWindowSize(420,320);
            if(button("Console")) {
                consoleGui.toggle();
            }
            imageViewer.drawToggleButton();
            if(button("File Viewer")) {
                fileViewerOpen.set(!fileViewerOpen.get());
                //FileBrowse.show(new ImBoolean(fileViewerOpen));
            }
            if(button("Scene Info")) {
                infoOpen = !infoOpen;
            }
            if(button("Crash")) {
                end();
                endFrame();
                throw new RuntimeException("[DebugGui]: Pressed the red button");
            }
            ecsGui.drawToggleButton();
            commandViewer.drawToggleButton();

            end();
        }
    }


    @Override
    public boolean input(RelicApplication relicApplication) {
        ImGuiIO imGuiIO = ImGui.getIO();
        Vector2f mousePos = Input.getInstance().getMousePosition();
        imGuiIO.addMousePosEvent(mousePos.x, mousePos.y);
        imGuiIO.addMouseButtonEvent(0, Input.getInstance().getMouseButtonsDown().contains(GLFW.GLFW_MOUSE_BUTTON_1));
        imGuiIO.addMouseButtonEvent(1, Input.getInstance().getMouseButtonsDown().contains(GLFW.GLFW_MOUSE_BUTTON_2));

        return imGuiIO.getWantCaptureMouse() || imGuiIO.getWantCaptureKeyboard();
    }

    private float average() {
        if(frameTimes == null || frameTimes.isEmpty()) {
            return 0;
        }

        double sum = 0.0;
        for(Float f : frameTimes) {
            sum += f;
        }

        return (float) (sum / frameTimes.size());
    }
}
