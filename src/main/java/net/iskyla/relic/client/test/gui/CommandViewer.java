package net.iskyla.relic.client.test.gui;

import net.iskyla.relic.RelicApplication;
import net.iskyla.relic.core.gui.GuiContext;
import net.iskyla.relic.core.gui.drawable.GuiWindow;

import static imgui.flag.ImGuiWindowFlags.*;

public class CommandViewer extends GuiWindow {

	public CommandViewer(RelicApplication relicApplication) {
		super(new GuiInfo(
				"Command Viewer",
				NoResize | NoScrollbar | AlwaysAutoResize
		), relicApplication);
	}

	@Override
	protected void draw(GuiContext ctx) {
		int index = 0;
//		for(StaticCommandBuffer.DrawCommandStruct command : StaticCommandBuffer.COMMANDS) {
//			if(treeNode(String.valueOf(index), "Command " + index)) {
//				drawCommandInfo(command);
//				treePop();
//			}
//			index++;
//		}
	}

//	private void drawCommandInfo(StaticCommandBuffer.DrawCommandStruct command) {
//		text("Count: " + command.indexCount());
//		text("InstanceCount: " + command.instanceCount());
//		text("FirstIndex: " + command.firstIndex());
//		text("BaseVertex: " + command.baseVertex());
//		text("BaseInstance: " + command.baseInstance());
//	}


}
