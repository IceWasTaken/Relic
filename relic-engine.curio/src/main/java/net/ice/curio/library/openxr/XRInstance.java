package net.ice.curio.library.openxr;

import net.ice.curio.Curio;
import net.ice.curio.graphics.VRInstance;
import org.lwjgl.PointerBuffer;
import org.lwjgl.openxr.*;
import org.lwjgl.system.MemoryStack;
import org.tinylog.Logger;

import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

import static net.ice.curio.library.openxr.XRUtil.checkXR;
import static org.lwjgl.openxr.EXTDebugUtils.*;
import static org.lwjgl.openxr.KHROpenGLEnable.XR_TYPE_GRAPHICS_BINDING_OPENGL_WAYLAND_KHR;
import static org.lwjgl.openxr.XR10.*;
import static org.lwjgl.openxr.XR10.xrPollEvent;

//https://openxr-tutorial.com//linux/opengl/2-setup.html#creating-an-instance
public class XRInstance extends VRInstance {

	private final Set<String> apiLayers = Set.of(

	);

	private final Set<String> instanceExtensions = Set.of(
			XR_EXT_DEBUG_UTILS_EXTENSION_NAME
	);

	private Set<String> activeInstanceExtensions;

	private XrSystemProperties xrSystemProperties;
	private XrSession xrSession;
	private final XrInstance xrInstance;

	private XrDebugUtilsMessengerCreateInfoEXT debugUtilsCreateInfo;
	private long debugHandle;
	private long systemID;
	private boolean sessionRunning = false;
	private int formFactor = XR_FORM_FACTOR_HEAD_MOUNTED_DISPLAY;


	public XRInstance(Curio curio) {
		super(curio);
		Logger.info("Creating OpenXR instance");

		try(MemoryStack stack = MemoryStack.stackPush()) {
			XrApplicationInfo applicationInfo = XrApplicationInfo.calloc(stack)
					.applicationName(stack.UTF8("CurioXRInstance"))
					.applicationVersion(1)
					.engineName(stack.UTF8("Curio"))
					.engineVersion(1)
					.apiVersion(XR_API_VERSION_1_0);

			Set<String> activeAPILayers = new HashSet<>();
			activeInstanceExtensions = new HashSet<>();

			IntBuffer apiLayerPropertiesCount = stack.mallocInt(1);
			checkXR(xrEnumerateApiLayerProperties(apiLayerPropertiesCount, null), "Failed to enumerate OpenXR API layer properties (1)");
			XrApiLayerProperties.Buffer layerProperties = XrApiLayerProperties.calloc(apiLayerPropertiesCount.get(0), stack);
			layerProperties.forEach(apiLayerProperties -> apiLayerProperties.type(XR_TYPE_API_LAYER_PROPERTIES));
			checkXR(xrEnumerateApiLayerProperties(apiLayerPropertiesCount, layerProperties), "Failed to enumerate OpenXR API layer properties (2)");

			for(String requestedLayer : apiLayers) {
				for(XrApiLayerProperties apiLayerProperties : layerProperties) {
					if(apiLayerProperties.layerNameString().equals(requestedLayer)) {
						activeAPILayers.add(requestedLayer);
						break;
					}
				}
			}

			IntBuffer instanceExtensionsCount = stack.mallocInt(1);
			checkXR(xrEnumerateInstanceExtensionProperties("", instanceExtensionsCount, null), "Failed to enumerate OpenXR API instance extension properties (1)");
			XrExtensionProperties.Buffer extensionProperties = XrExtensionProperties.calloc(instanceExtensionsCount.get(0), stack);
			extensionProperties.forEach((ex) -> ex.type(XR_TYPE_EXTENSION_PROPERTIES));
			checkXR(xrEnumerateInstanceExtensionProperties("", instanceExtensionsCount, extensionProperties), "Failed to enumerate OpenXR API instance extension properties (2)");

			for(String requestedExtension : instanceExtensions) {
				boolean found = false;
				for(XrExtensionProperties extensionProperty : extensionProperties) {
					if(extensionProperty.extensionNameString().equals(requestedExtension)) {
						Logger.info("Found OpenXR instance extension: " + requestedExtension);
						activeInstanceExtensions.add(requestedExtension);
						found = true;
						break;
					}
				}

				if(!found) {
					Logger.error("Failed to find OpenXR instance extension: {}", requestedExtension);
				}
			}

			PointerBuffer apiLayersBuffer = stack.mallocPointer(activeAPILayers.size());
			PointerBuffer instanceExtensionsPointer = stack.mallocPointer(activeInstanceExtensions.size());
			for(String requestedLayer : activeAPILayers) {
				apiLayersBuffer.put(stack.UTF8(requestedLayer));
			}
			for(String requestedExtension : activeInstanceExtensions) {
				instanceExtensionsPointer.put(stack.UTF8(requestedExtension));
			}

			apiLayersBuffer.flip();
			instanceExtensionsPointer.flip();


			XrInstanceCreateInfo instanceCreateInfo = XrInstanceCreateInfo.calloc(stack)
					.type(XR_TYPE_INSTANCE_CREATE_INFO)
					.createFlags(0)
					.applicationInfo(applicationInfo)
					.enabledApiLayerNames(apiLayersBuffer)
					.enabledExtensionNames(instanceExtensionsPointer);

			PointerBuffer instance = stack.mallocPointer(1);
			checkXR(xrCreateInstance(instanceCreateInfo, instance), "Failed to create OpenXR instance");

			xrInstance = new XrInstance(instance.get(0), instanceCreateInfo);


		}
	}

	@Override
	public void init() {
		createDebugMessenger();
		getSystemID();
		createSession(curio);
	}

	@Override
	public void pollEvents() {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			XrEventDataBuffer eventData = XrEventDataBuffer.calloc(stack);
			while(xrPollEvent(xrInstance, eventData) == XR_SUCCESS) {
				switch(eventData.type()) {
					case XR_TYPE_EVENT_DATA_EVENTS_LOST -> {
						XrEventDataEventsLost eventsLost = XrEventDataEventsLost.create(XrEventDataBaseHeader.create(eventData.address()));
						Logger.info("OpenXR: Events lost: {}", eventsLost.lostEventCount());
					}
					case XR_TYPE_EVENT_DATA_INSTANCE_LOSS_PENDING -> {
						XrEventDataInstanceLossPending instanceLossPending = XrEventDataInstanceLossPending.create(eventData.address());
						Logger.info("OpenXR: Instance loss pending: {}", instanceLossPending.lossTime());
						sessionRunning = false;
					}
				}
			}
		}
	}

	@Override
	public void destroy() {

	}

	private void createInstance() {

	}

	private void destroyInstance() {

	}

	private void createDebugMessenger() {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			debugUtilsCreateInfo = XrDebugUtilsMessengerCreateInfoEXT.calloc(stack)
					.type(XR_TYPE_DEBUG_UTILS_MESSENGER_CREATE_INFO_EXT)
					.messageSeverities(
							XR_DEBUG_UTILS_MESSAGE_SEVERITY_ERROR_BIT_EXT |
									XR_DEBUG_UTILS_MESSAGE_SEVERITY_WARNING_BIT_EXT |
									XR_DEBUG_UTILS_MESSAGE_SEVERITY_INFO_BIT_EXT |
									XR_DEBUG_UTILS_MESSAGE_SEVERITY_VERBOSE_BIT_EXT
					)
					.messageTypes(
							XR_DEBUG_UTILS_MESSAGE_TYPE_CONFORMANCE_BIT_EXT |
									XR_DEBUG_UTILS_MESSAGE_TYPE_GENERAL_BIT_EXT |
									XR_DEBUG_UTILS_MESSAGE_TYPE_PERFORMANCE_BIT_EXT |
									XR_DEBUG_UTILS_MESSAGE_TYPE_VALIDATION_BIT_EXT
					)
					.userCallback(((messageSeverity, messageTypes, callbackData, userData) -> {
						XrDebugUtilsMessengerCallbackDataEXT callbackDataEXT = XrDebugUtilsMessengerCallbackDataEXT.create(callbackData);
						if ((messageSeverity & XR_DEBUG_UTILS_MESSAGE_SEVERITY_INFO_BIT_EXT) != 0) {
							Logger.info("XrDebugUtilsCallback, {}", callbackDataEXT.messageString());
						} else if ((messageSeverity & XR_DEBUG_UTILS_MESSAGE_SEVERITY_WARNING_BIT_EXT) != 0) {
							Logger.warn("XrDebugUtilsCallback, {}", callbackDataEXT.messageString());
						} else if ((messageSeverity & XR_DEBUG_UTILS_MESSAGE_SEVERITY_ERROR_BIT_EXT) != 0) {
							Logger.error("XrDebugUtilsCallback, {}", callbackDataEXT.messageString());
						} else {
							Logger.debug("XrDebugUtilsCallback, {}", callbackDataEXT.messageString());
						}
						return XR_FALSE;
					}));

			PointerBuffer messenger = stack.mallocPointer(1);
			if(activeInstanceExtensions.contains(XR_EXT_DEBUG_UTILS_EXTENSION_NAME)) {
				if(!xrInstance.getCapabilities().XR_EXT_debug_utils) {
					Logger.error("XR_EXT_debug_utils supported but also not supported (???)");
				}
				EXTDebugUtils.xrCreateDebugUtilsMessengerEXT(xrInstance, debugUtilsCreateInfo, messenger);
			}
			debugHandle = messenger.get(0);
		}
	}

	private void destroyDebugMessenger() {

	}

	private void getInstanceProperties() {

	}

	private void getSystemID() {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			XrSystemGetInfo systemGetInfo = XrSystemGetInfo.calloc(stack)
					.type(XR_TYPE_SYSTEM_GET_INFO)
					.formFactor(formFactor);

			LongBuffer handleBuffer = stack.mallocLong(1);
			checkXR(xrGetSystem(xrInstance, systemGetInfo, handleBuffer), "Failed to get OpenXR system ID");
			this.systemID = handleBuffer.get(0);

			XrSystemProperties systemProperties = XrSystemProperties.calloc(stack);
			checkXR(xrGetSystemProperties(xrInstance, systemID, systemProperties), "Failed to get OpenXR system properties");
			xrSystemProperties = systemProperties;
			Logger.info("---OpenXR System Properties---");
			Logger.info("System Name: {}", systemProperties.systemNameString());
			Logger.info("Vendor ID: {} ({})", systemProperties.vendorId(), getVendorIDStr(systemProperties.vendorId()));
			Logger.info("System ID: {}\n", systemProperties.systemId());

			Logger.info("---OpenXR Tracking Properties---");
			Logger.info("Orientation Tracking: {}", systemProperties.trackingProperties().orientationTracking());
			Logger.info("Position Tracking: {}\n", systemProperties.trackingProperties().positionTracking());

			Logger.info("---OpenXR Graphics Properties---");
			Logger.info("Max Swapchain Image Width: {}", systemProperties.graphicsProperties().maxSwapchainImageWidth());
			Logger.info("Max Swapchain Image Height: {}", systemProperties.graphicsProperties().maxSwapchainImageHeight());
			Logger.info("Max Layer #: {}\n", systemProperties.graphicsProperties().maxLayerCount());
		}
	}

	private void createSession(Curio curio) {
		try(MemoryStack stack = MemoryStack.stackPush()) {
			XrGraphicsBindingOpenGLWaylandKHR openGLWaylandKHR = XrGraphicsBindingOpenGLWaylandKHR.calloc(stack)
					.type(XR_TYPE_GRAPHICS_BINDING_OPENGL_WAYLAND_KHR)
					.display(curio.getWindow().getDisplayPointer());



			XrSessionCreateInfo sessionCreateInfo = XrSessionCreateInfo.calloc(stack)
					.type(XR_TYPE_SESSION_CREATE_INFO)
					.next(openGLWaylandKHR)
					.createFlags(0)
					.systemId(systemID);

			PointerBuffer session = stack.mallocPointer(1);
			checkXR(xrCreateSession(xrInstance, sessionCreateInfo, session), "Failed to create OpenXR session");
			xrSession = new XrSession(session.get(), xrInstance);
		}
	}

	private String getVendorIDStr(int vendorID) {
		return switch(vendorID) {
			case 10291 -> "Oculus / Meta";
			case 10462 -> "Valve / SteamVR";
			default -> "Unknown";
		};
	}


}
