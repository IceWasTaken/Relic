package net.ice.curio.system;

import org.tinylog.Logger;

import java.time.ZoneId;
import java.util.Locale;

import static net.ice.curio.system.SystemInfo.OSArchitecture.*;



public class SystemInfo {

    private final OperatingSystem operatingSystem;
    private final String osVersion;

    private final JavaLTSVersion javaVersion;
    private final String javaVendor;

    private final OSArchitecture osArchitecture;
    private final int processors;
    private final long maxMemory;

    private final Locale locale;
    private final ZoneId timezone;

    public SystemInfo() {
        this.operatingSystem = getOSType();
        this.osVersion = System.getProperty("os.version");

        this.javaVersion = getJavaVersion();
        this.javaVendor = System.getProperty("java.vendor");

        Runtime runtime = Runtime.getRuntime();
        this.osArchitecture = getOSArchitecture();
        this.processors = runtime.availableProcessors();
        this.maxMemory = runtime.maxMemory();

        this.locale = Locale.getDefault();
        this.timezone = ZoneId.systemDefault();
    }

    public static void logSystemInfo() {
        SystemInfo systemInfo = new SystemInfo();

        Logger.info("[SystemInfo]: OS Type: {}", getOSType());
        Logger.info("[SystemInfo]: OS Version: {}", systemInfo.osVersion);

        Logger.info("[SystemInfo]: Java Version: {}", systemInfo.javaVersion);
        Logger.info("[SystemInfo]: Java Vendor: {}", systemInfo.javaVendor);

        Logger.info("[SystemInfo]: CPU Architecture: {}", getOSArchitecture());
        Logger.info("[SystemInfo]: Processor Count: {}", systemInfo.processors);
        Logger.info("[SystemInfo]: Max Memory (MB): {}", (systemInfo.maxMemory / (1024 * 1024)));

        Logger.info("[SystemInfo]: Locale: {}", systemInfo.locale);
        Logger.info("[SystemInfo]: Timezone: {} ", systemInfo.timezone);

    }

    public static OperatingSystem getOSType() {
        String os = System.getProperty("os.name", "generic");

        if(os != null) {
            os = os.toLowerCase(Locale.ENGLISH);
            if(os.startsWith("windows")) {
                return OperatingSystem.WINDOWS;
            } else if (os.startsWith("mac") || os.startsWith("macos")) {
                return OperatingSystem.MAC;
            } else if (os.startsWith("linux")) {
                return OperatingSystem.LINUX;
            } else {
                return OperatingSystem.OTHER;
            }
        }
        return OperatingSystem.UNKNOWN_OR_NULL;
    }

    public static OSArchitecture getOSArchitecture() {
        String architecture = System.getProperty("os.arch");

        if(architecture != null) {
            architecture = architecture.toLowerCase(Locale.ENGLISH);
            if(architecture.startsWith("amd64") || architecture.startsWith(AMD64.alias)) {
                return AMD64;
            } else if (architecture.startsWith("arm64") || architecture.startsWith(ARM64.alias)) {
                return ARM64;
            } else if (architecture.startsWith("x86") || architecture.startsWith(x86.alias)) {
                return x86;
            } else {
                return UNKNOWN;
            }
        }
        return UNKNOWN;
    }

    public static JavaLTSVersion getJavaVersion() {
         String version = System.getProperty("java.version");
         if(version != null) {
             if(version.contains("25")) {
                 return JavaLTSVersion.JAVA_25;
             } else if(version.contains("21")) {
                 return JavaLTSVersion.JAVA_21;
             } else if(version.contains("17")) {
                 return JavaLTSVersion.JAVA_17;
             } else if(version.contains("11")) {
                 return JavaLTSVersion.JAVA_11;
             } else {
                 return JavaLTSVersion.NON_LTS_VERSION;
             }
         }
         return JavaLTSVersion.NON_LTS_VERSION;
    }

    public static void logUsedMemory() {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();

        long memoryBytes = runtime.totalMemory() - runtime.freeMemory();
        long memoryKB = memoryBytes / 1024;
        long memoryMB = memoryKB / 1024;

        Logger.info("Used memory: {} MB.", memoryMB);
    }

    public static void logUnusedMemory() {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();

        long memoryBytes = runtime.freeMemory();
        long memoryKB = memoryBytes / 1024;
        long memoryMB = memoryKB / 1024;

        Logger.info("Unused memory: {} MB.", memoryMB);
    }



    public enum JavaLTSVersion {

        JAVA_25,
        JAVA_21,
        JAVA_17,
        JAVA_11,
        NON_LTS_VERSION

    }

    public enum OSArchitecture {
        AMD64("x86_64"),
        ARM64("aarch64"),
        x86("IA-32"),
        UNKNOWN("unknown");

        public String alias;

        OSArchitecture(String alias) {
            this.alias = alias;
        }
    }

    public enum OperatingSystem {
        WINDOWS,
        MAC,
        LINUX,
        OTHER,
        UNKNOWN_OR_NULL
    }
}
