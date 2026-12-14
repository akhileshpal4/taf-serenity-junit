package com.akhilesh.test.utils;

import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.core.Serenity;
import net.serenitybdd.core.pages.WebElementFacade;
import net.thucydides.core.steps.StepEventBus;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class WebUtils {

    static WebDriver driver = Serenity.getDriver();

    public static Map<String, String> getParams() throws MalformedURLException {
        String url = driver.getCurrentUrl();

        URI uri = URI.create(url);
        String query = uri.getQuery();

        Map<String, String> parameters = new HashMap<>();
        if (query != null) {
            for (String pair : query.split("&")) {
                String[] parts = pair.split("=", 2);
                parameters.put(
                        URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                        parts.length > 1
                                ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                                : ""
                );
            }
        }
        return parameters;
    }

    public static int getPortNum(String url) throws MalformedURLException, URISyntaxException {
        URI uri = new URI(url);
        URL urlParts = uri.toURL();
        return urlParts.getPort();

    }

    public static boolean switchWindowByTitle(String title) {
        boolean foundWindow = false;
        Pattern pattern = Pattern.compile(title);
        ArrayList<String> windows = new ArrayList<>(driver.getWindowHandles());
        for (int i = 0; i < windows.size(); i++) {
            driver.switchTo().window(windows.get(i));
            Matcher match = pattern.matcher(driver.getTitle());
            if (match.find()) {
                foundWindow = true;
                break;
            }
        }
        return foundWindow;
    }

    public static boolean switchWindowByUrl(String url) {
        boolean foundWindow = false;
        Pattern pattern = Pattern.compile(url);
        ArrayList<String> windows = new ArrayList<>(driver.getWindowHandles());
        for (int i = 0; i < windows.size(); i++) {
            driver.switchTo().window(windows.get(i));
            Matcher match = pattern.matcher(driver.getCurrentUrl());
            if (match.find()) {
                foundWindow = true;
                break;
            }
        }
        return foundWindow;
    }

    public static void waitForWindowByTitle(String title, long maxWait) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofMillis(maxWait * 1000));
        wait.until(new ExpectedCondition<Boolean>() {
            public Boolean apply(WebDriver driver) {
                return switchWindowByTitle(title);
            }
        });
    }

    public static void waitForWindowByUrl(String url, long maxWait) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofMillis(maxWait * 1000));
        wait.until(new ExpectedCondition<Boolean>() {
            public Boolean apply(WebDriver driver) {
                return switchWindowByUrl(url);
            }
        });
    }

    public static void openNewWindow(String url) {
        ((JavascriptExecutor) driver).executeScript("window.open('');");
        switchWindowByUrl("about:blank");
        driver.get(url);
    }

    public static void switchToNewWindow(String url) {
        driver.switchTo().newWindow(WindowType.WINDOW).get(url);
    }

    public static void switchToNewTab(String url) {
        driver.switchTo().newWindow(WindowType.TAB).get(url);
    }

    public static void switchToIframe(String nameOfFrame, long maxWait) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofMillis(maxWait * 1000));
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(nameOfFrame));
    }

    public static void switchToIframeUsingWebElement(WebElement element) {
        driver.switchTo().frame(element);
    }

    public static void switchToIframeById(String name) {
        driver.switchTo().frame(name);
    }

    public static void switchToParentFrame() {
        driver.switchTo().parentFrame();
    }

    public static void switchToDefaultFrame() {
        driver.switchTo().defaultContent();
    }

    public static void zoomIn(double zoomLevel) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.body.style.zoom='" + zoomLevel + "%'");
    }

    public static void zoomOut(double zoomLevel) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.body.style.zoom='" + zoomLevel + "%'");
    }

    public static void resetZoom() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.body.style.zoom='100%'");
    }

    public static int getZoomLevel() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        String zoom = (String) js.executeScript("return document.body.style.zoom");
        return zoom.isEmpty() ? 100 : (int) Double.parseDouble(zoom.replace("%", ""));
    }

    public static void disableSoftAssets() {
        StepEventBus.getEventBus().disableSoftAsserts();
    }

    public static void disableSoftAsserts() {
        StepEventBus.getEventBus().disableSoftAsserts();
    }

    public static void JSClick(WebElement element) {
        try {
            log.info("Clicking on element ::: " + element.getText());
            ((JavascriptExecutor) driver).executeScript("arguments[0].click()", element);
            log.info("Javascript Click done on element successfully");
        } catch (Exception e) {
            log.info("Javascript Click not done on element");
        }
    }

    public static void scrollToView(By by) throws InterruptedException {
        WebElement element = driver.findElement(by);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView(true);", element);
    }

    public static void scrollToView(WebElementFacade element) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView(true);", element);
    }

    public static void switchToNewestWindow() {
        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(tabs.get(tabs.size() - 1));
    }

    public static void closeWindowByTitle(String title) {
        switchWindowByTitle(title);
        driver.close();
    }

    public static void closeWindowByURL(String url) {
        switchWindowByUrl(url);
        driver.close();
    }

    public static void closeWindows(int no) {
        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(tabs.get(no));
        driver.close();
    }

    public static void switchingWindows(int number) {
        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(tabs.get(number));
    }
}
