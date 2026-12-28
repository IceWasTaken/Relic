package net.ice.curio.library.openxr;

import static org.lwjgl.openxr.XR10.XR_ERROR_GRAPHICS_DEVICE_INVALID;
import static org.lwjgl.openxr.XR10.XR_ERROR_RUNTIME_FAILURE;

public class XRUtil {

	public static void checkXR(int result, String msg) {
		if(result != 0) {
			throw switch(result) {
				case XR_ERROR_RUNTIME_FAILURE -> new RuntimeException(format(msg, "XR_ERROR_RUNTIME_FAILURE"));
				case XR_ERROR_GRAPHICS_DEVICE_INVALID -> new RuntimeException(format(msg, "XR_ERROR_GRAPHICS_DEVICE_INVALID"));
				default -> new RuntimeException(format(msg, "Unknown result: [" + result + "]"));
			};
		}
	}

	private static String format(String message, String message2) {
		return message + " - " + message2;
	}
}
