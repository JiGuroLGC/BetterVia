package features.enhance;

import xposed.Hook;

public final class RandomUaHelper {

    private RandomUaHelper() {}

    public static String generateRandomUserAgent() {
        java.util.Random rnd = new java.util.Random();

        java.util.List<String> platforms = new java.util.ArrayList<String>();
        if (Hook.uaAndroid) platforms.add("android");
        if (Hook.uaIos) platforms.add("ios");
        if (Hook.uaWindows) platforms.add("windows");
        if (Hook.uaMacos) platforms.add("macos");
        if (Hook.uaLinux) platforms.add("linux");
        if (platforms.isEmpty()) platforms.add("android");

        java.util.List<String> browsers = new java.util.ArrayList<String>();
        if (Hook.uaChrome) browsers.add("chrome");
        if (Hook.uaSafari) browsers.add("safari");
        if (Hook.uaEdge) browsers.add("edge");
        if (Hook.uaFirefox) browsers.add("firefox");
        if (browsers.isEmpty()) browsers.add("chrome");

        String platform = platforms.get(rnd.nextInt(platforms.size()));
        java.util.List<String> validBrowsers = new java.util.ArrayList<String>();
        for (String b : browsers) {
            if ("ios".equals(platform)) {
                if ("chrome".equals(b)
                        || "safari".equals(b)
                        || "edge".equals(b)
                        || "firefox".equals(b)) validBrowsers.add(b);
            } else if ("android".equals(platform)) {
                if ("chrome".equals(b) || "firefox".equals(b) || "edge".equals(b))
                    validBrowsers.add(b);
            } else {
                validBrowsers.add(b);
            }
        }
        if (validBrowsers.isEmpty()) validBrowsers.add("chrome");
        String browser = validBrowsers.get(rnd.nextInt(validBrowsers.size()));

        return buildUA(platform, browser, rnd);
    }

    private static String buildUA(String platform, String browser, java.util.Random rnd) {
        if ("android".equals(platform)) {
            return buildAndroidUA(browser, rnd);
        } else if ("ios".equals(platform)) {
            return buildIOSUA(browser, rnd);
        } else if ("windows".equals(platform)) {
            return buildDesktopUA(Hook.uaWindowsTokens, browser, rnd);
        } else if ("macos".equals(platform)) {
            return buildDesktopUA(Hook.uaMacosTokens, browser, rnd);
        } else {
            return buildDesktopUA(Hook.uaLinuxTokens, browser, rnd);
        }
    }

    private static String buildAndroidUA(String browser, java.util.Random rnd) {
        String[] androidVersions = splitTrim(Hook.uaAndroidVersions);
        String[] devices = splitTrim(Hook.uaAndroidDevices);
        if (androidVersions.length == 0) androidVersions = new String[] {"14"};
        if (devices.length == 0) devices = new String[] {"Pixel 8"};

        String androidVer = androidVersions[rnd.nextInt(androidVersions.length)];
        String device = devices[rnd.nextInt(devices.length)];

        if ("chrome".equals(browser) || "edge".equals(browser)) {
            int major = 100 + rnd.nextInt(32);
            int build = 4000 + rnd.nextInt(3000);
            int patch = 100 + rnd.nextInt(200);
            String ua =
                    "Mozilla/5.0 (Linux; Android "
                            + androidVer
                            + "; "
                            + device
                            + ") "
                            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/"
                            + major
                            + ".0."
                            + build
                            + "."
                            + patch
                            + " "
                            + "Mobile Safari/537.36";
            if ("edge".equals(browser)) ua += " Edg/" + major + ".0." + build + "." + patch;
            return ua;
        } else {
            int major = 100 + rnd.nextInt(32);
            return "Mozilla/5.0 (Android "
                    + androidVer
                    + "; "
                    + device
                    + "; rv:"
                    + major
                    + ".0) "
                    + "Gecko/20100101 Firefox/"
                    + major
                    + ".0";
        }
    }

    private static String buildIOSUA(String browser, java.util.Random rnd) {
        String[] iosVersions = splitTrim(Hook.uaIosVersions);
        if (iosVersions.length == 0) iosVersions = new String[] {"17.0"};
        String iosVerDotted = iosVersions[rnd.nextInt(iosVersions.length)];
        String iosVer = iosVerDotted.replace('.', '_');
        String device = rnd.nextBoolean() ? "iPhone" : "iPad";

        if ("safari".equals(browser)) {
            return "Mozilla/5.0 ("
                    + device
                    + "; CPU "
                    + device
                    + " OS "
                    + iosVer
                    + " like Mac OS X) "
                    + "AppleWebKit/605.1.15 (KHTML, like Gecko) "
                    + "Version/"
                    + iosVerDotted
                    + " Mobile/15E148 Safari/604.1";
        } else if ("chrome".equals(browser)) {
            int major = 100 + rnd.nextInt(32);
            return "Mozilla/5.0 ("
                    + device
                    + "; CPU "
                    + device
                    + " OS "
                    + iosVer
                    + " like Mac OS X) "
                    + "AppleWebKit/605.1.15 (KHTML, like Gecko) "
                    + "CriOS/"
                    + major
                    + ".0."
                    + (4000 + rnd.nextInt(3000))
                    + "."
                    + (100 + rnd.nextInt(200))
                    + " Mobile/15E148 Safari/604.1";
        } else if ("edge".equals(browser)) {
            int major = 100 + rnd.nextInt(32);
            return "Mozilla/5.0 ("
                    + device
                    + "; CPU "
                    + device
                    + " OS "
                    + iosVer
                    + " like Mac OS X) "
                    + "AppleWebKit/605.1.15 (KHTML, like Gecko) "
                    + "EdgiOS/"
                    + major
                    + ".0."
                    + (4000 + rnd.nextInt(3000))
                    + "."
                    + (100 + rnd.nextInt(200))
                    + " Mobile/15E148 Safari/604.1";
        } else {
            int major = 100 + rnd.nextInt(32);
            return "Mozilla/5.0 ("
                    + device
                    + "; CPU "
                    + device
                    + " OS "
                    + iosVer
                    + " like Mac OS X) "
                    + "AppleWebKit/605.1.15 (KHTML, like Gecko) "
                    + "FxiOS/"
                    + major
                    + ".0 Mobile/15E148 Safari/605.1.15";
        }
    }

    private static String buildDesktopUA(String osTokensCsv, String browser, java.util.Random rnd) {
        String[] tokens = splitTrim(osTokensCsv);
        if (tokens.length == 0) tokens = new String[] {"Windows NT 10.0; Win64; x64"};
        String osToken = tokens[rnd.nextInt(tokens.length)];
        if ("firefox".equals(browser)) {
            int major = 100 + rnd.nextInt(32);
            return "Mozilla/5.0 ("
                    + osToken
                    + "; rv:"
                    + major
                    + ".0) "
                    + "Gecko/20100101 Firefox/"
                    + major
                    + ".0";
        } else {
            int major = 100 + rnd.nextInt(32);
            int build = 4000 + rnd.nextInt(3000);
            int patch = 100 + rnd.nextInt(200);
            String ua =
                    "Mozilla/5.0 ("
                            + osToken
                            + ") "
                            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/"
                            + major
                            + ".0."
                            + build
                            + "."
                            + patch
                            + " "
                            + "Safari/537.36";
            if ("edge".equals(browser)) ua += " Edg/" + major + ".0." + build + "." + patch;
            return ua;
        }
    }

    private static String[] splitTrim(String csv) {
        if (csv == null || csv.trim().isEmpty()) return new String[0];
        String[] parts = csv.split(",");
        java.util.List<String> result = new java.util.ArrayList<String>();
        for (String p : parts) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty()) result.add(trimmed);
        }
        return result.toArray(new String[result.size()]);
    }
}
