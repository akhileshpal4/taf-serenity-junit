package com.akhilesh.test.utils;

import net.serenitybdd.core.Serenity;
import net.serenitybdd.core.webdriver.RemoteDriver;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class DriverUtils {
    private static final Logger logger = LoggerFactory.getLogger(DriverUtils.class);

    /**
     * get name of the browser in session- safari, chrome, edge etc
     *
     * @return browser name
     */
    public static String getBrowserName() {
        return RemoteDriver.of(Serenity.getDriver()).getCapabilities().getBrowserName().toLowerCase(Locale.ROOT);
    }

    /**
     * get version of the browser in session- safari, chrome, edge etc
     *
     * @return browser name
     */
    public static String getBrowserVersion() {
        return RemoteDriver.of(Serenity.getDriver()).getCapabilities().getBrowserVersion();
    }

    /**
     * get current sessionID
     *
     * @return String : current sessionID
     */
    public static String getCurrentSessionID() {
        return RemoteDriver.of(Serenity.getDriver()).getSessionId().toString();
    }

    /**
     * get execution platform
     *
     * @return String : platform name
     */
    public static String getPlatform() {
        return RemoteDriver.of(Serenity.getDriver()).getCapabilities().getPlatformName().toString();
    }

    /**
     * get list of Capabilities
     *
     * @return Map of capabilities
     */
    public static Map<String, Object> getCapabilities() {
        return RemoteDriver.of(Serenity.getDriver()).getCapabilities().asMap();
    }

    /**
     * get expected browser version, if provided
     *
     * @return browser version
     */
    public static String getExpectedBrowserVersion() {
        return SerenityPropertyHelper.getProperty("webdriver.remote.browser.version");
    }

    /**
     * returns node ID based on the port number
     * for selenium 4 (4444 and 5555)
     *
     * @return nodeId or "nodeID not found"
     */
    private static String getNodeId(String webdriverUrl) {
        if (StringUtils.isBlank(webdriverUrl)) {
            return "nodeID not found";
        }

        try {
            int port = getPortNumber(webdriverUrl);
            if (port != 4444 && port != 5555) {
                return "nodeID not found";
            }

            Map<String, Object> nodeDetails = GridUtils.readGridCurrentNodeDetails(
                    GridUtils.getGridCurrentNodeDetails(webdriverUrl));
            Object nodeUri = nodeDetails.get("nodeUri");
            if (nodeUri == null) {
                nodeUri = nodeDetails.get("node");
            }
            return nodeUri == null ? "nodeID not found" : nodeUri.toString();
        } catch (Exception exception) {
            logger.debug("Unable to determine node ID", exception);
            return "nodeID not found";
        }
    }

    /**
     * get nodeID for current environment
     *
     * @return nodeID for current environment and "nodeID not found, running on local"
     * then return "nodeID not found, running on local"
     */
    public static String getNodeId() {
        String environment = System.getProperty("environment");
        String nodeId = "nodeID not found, running on local";
        if (StringUtils.isNotBlank(environment) && !environment.equalsIgnoreCase("local")) {
            String webdriverUrl = SerenityPropertyHelper.getProperty("webdriver.remote.url");
            if (StringUtils.isNotBlank(webdriverUrl)) {
                nodeId = getNodeId(webdriverUrl);
            }
        }
        return nodeId;
    }

    /**
     * get expected browser version, if provided
     *
     * @return browser version
     */
    public static String getDeviceId() {
        return SerenityPropertyHelper.getProperty("appium.deviceName");
    }

    /**
     * print driver connection details
     * capture source of test run
     *
     * @return Map containing driver details
     */
    public static Map<String, String> returnDriverDetails() {
        final String DRIVER = SerenityPropertyHelper.getProperty("webdriver.remote.driver");
        final String SYS_USER = System.getProperty("user.name");
        final String IS_BITRISE = System.getProperty("bitrise");

        Map<String, String> driverInformation = new LinkedHashMap<>();
        String sourceRun = (!StringUtils.isEmpty(SYS_USER) && !SYS_USER.equalsIgnoreCase("builder")) ? "JENKINS"
                : ((!StringUtils.isEmpty(IS_BITRISE) && IS_BITRISE.equalsIgnoreCase("bitrise")) ? "BITRISE"
                : "MANUAL");
        String browserVersion = (StringUtils.isBlank(getBrowserVersion())
                && StringUtils.isBlank(getExpectedBrowserVersion()))
                ? "No browser Version found.Either missing webdriver.driver or Mobile Native Test"
                : ((StringUtils.isNotBlank(getBrowserVersion()) && getBrowserVersion().equalsIgnoreCase(getExpectedBrowserVersion()))
                ? getBrowserVersion()
                : ((StringUtils.isBlank(getBrowserVersion()) && StringUtils.isNotBlank(getExpectedBrowserVersion()))
                ? getExpectedBrowserVersion()
                : getBrowserVersion()));

        String browserName = StringUtils.isBlank(getBrowserName())
                ? "No browser Name found.Either not passing webdriver.driver or Mobile Native Test"
                : getBrowserName();
        String idKey = StringUtils.isNotBlank(DRIVER) && DRIVER.equalsIgnoreCase("appium") ? "deviceID" : "nodeID";
        String id = getNodeId().equalsIgnoreCase("nodeID not found")
                ? getDeviceId()
                : getNodeId();

        driverInformation.put("testSourceName", sourceRun);
        driverInformation.put("browserVersion", browserVersion);
        driverInformation.put("browserName", browserName);
        driverInformation.put("platform", getPlatform());
        driverInformation.put("sessionId", getCurrentSessionID());
        driverInformation.put(idKey, id);
        return driverInformation;
    }

    /**
     * prints current capabilities of the webdriver session
     */
    public static void printDriverDetails() {
        logger.info("***** PRINTING DRIVER CONNECTION DETAILS *****");
        try {
            for (Map.Entry<String, String> mapEntry : returnDriverDetails().entrySet()) {
                logger.info(mapEntry.getKey() + " : " + mapEntry.getValue());
            }
        } catch (Exception exception) {
            logger.debug("Cannot print driver details");
            exception.printStackTrace();
        }
    }

    /**
     * prints current capabilities of the webdriver session
     */
    public static void printCurrentCapabilities() {
        for (Map.Entry<String, Object> mapEntry : getCapabilities().entrySet()) {
            logger.info("capability: " + mapEntry.getKey() + " : " + mapEntry.getValue());
        }
    }

    private static int getPortNumber(String url) throws URISyntaxException {
        URI uri = new URI(url);
        return uri.getPort();
    }
}
