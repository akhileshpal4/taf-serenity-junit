package com.akhilesh.test.pages;

import com.akhilesh.test.utils.SerenityPropertyHelper;
import com.akhilesh.test.utils.exception.WaitException;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.core.exceptions.NoSuchElementException;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.PageUrls;
import net.serenitybdd.core.pages.WebElementFacade;
import net.serenitybdd.model.environment.ConfiguredEnvironment;
import net.thucydides.model.configuration.SystemPropertiesConfiguration;
import net.thucydides.model.util.EnvironmentVariables;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

@Slf4j
public class BasePage extends PageObject {

    public BasePage(WebDriver driver) {
        super(driver);
    }

    private static final String SERENITY_WAIT_PROPERTY = "webdriver.timeouts.implicitlywait";
    private static final int DEFAULT_TIMEOUT = 30000;

    private int getDefaultTimeout() {
        String serenityProperty = SerenityPropertyHelper.getProperty(SERENITY_WAIT_PROPERTY);
        return StringUtils.isNotEmpty(serenityProperty)
                ? Integer.parseInt(serenityProperty) : DEFAULT_TIMEOUT;
    }

    private int getWaitTime(int timeoutInMilliSeconds) {
        if (timeoutInMilliSeconds > 0) {
            return timeoutInMilliSeconds;
        } else {
            return getDefaultTimeout();
        }
    }

    public Integer getWaitTimeForPageLoad() {
        return Integer.valueOf(StringUtils.isNotEmpty(SerenityPropertyHelper.getProperty(SERENITY_WAIT_PROPERTY))
                ? SerenityPropertyHelper.getProperty(SERENITY_WAIT_PROPERTY)
                : String.valueOf(DEFAULT_TIMEOUT));
    }

    public void waitForPageLoadOrFail() {
        int timeoutInMilliSeconds = getDefaultTimeout();
        waitForPageLoadOrFail(timeoutInMilliSeconds);
    }

    public void waitForPageLoadOrFail(int timeInMilliSeconds) {
        Duration pageLoadTimeout = Duration.ofMillis(timeInMilliSeconds);
        try {
            getDriver().manage().timeouts().pageLoadTimeout(pageLoadTimeout);
            withTimeoutOf(pageLoadTimeout)
                    .waitFor(ExpectedConditions.jsReturnsValue(
                            "return document.readyState === 'complete';"));
        } catch (TimeoutException e) {
            throw new TimeoutException("The page didn't load within the specified time frame of "
                    + timeInMilliSeconds / 1000 + " seconds");
        } finally {
            getDriver().manage().timeouts().pageLoadTimeout(Duration.ofMillis(getDefaultTimeout()));
        }
    }

    public void waitForElementOrFail(WebElementFacade identifyingElement) {
        try {
            withTimeoutOf(Duration.ofMillis(getDefaultTimeout()))
                    .waitFor(ExpectedConditions.visibilityOf(identifyingElement));
        } catch (TimeoutException e) {
            throw new NoSuchElementException("Couldn't find element " + identifyingElement
                    + " on the given page.");
        }
    }

    public void waitForPageTitleAndElement(WebElementFacade identifyingElement, String expectedTitle) throws WaitException {
        try {
            withTimeoutOf(Duration.ofMillis(getDefaultTimeout()))
                    .waitFor(ExpectedConditions.titleIs(expectedTitle));
        } catch (TimeoutException e) {
            throw new WaitException.InvalidPageLoadException(e);
        }
        try {
            waitForElementOrFail(identifyingElement);
        } catch (NoSuchElementException e) {
            throw new NoSuchElementException("Couldn't find element " + identifyingElement
                    + " on the given page.");
        }
    }

    public void waitForPageAndElementOrFail(WebElementFacade identifyingElement, String expectedTitle) throws WaitException {
        try {
            waitForPageLoadOrFail(getDefaultTimeout());
            waitForPageTitleAndElement(identifyingElement, expectedTitle);
        } catch (Exception e) {
            handleException(e);
            throw new RuntimeException(e.getMessage());
        }
    }

    public void waitForPageAndElement(WebElementFacade identifyingElement, String expectedTitle) {
        try {
            waitForPageLoadOrFail(getDefaultTimeout());
            waitForPageTitleAndElement(identifyingElement, expectedTitle);
        } catch (Exception e) {
            handleException(e);
            throw new RuntimeException(e.getMessage());
        }
    }

    private void handleException(Exception e) {
        log.error("{}", e.getMessage(), e);
    }

    public void setPageBaseURL(String url) {
        EnvironmentVariables environmentVariables = ConfiguredEnvironment.getEnvironmentVariables();
        SystemPropertiesConfiguration configuration = new SystemPropertiesConfiguration(environmentVariables);
        configuration.setDefaultBaseUrl(url);
        PageUrls pageUrls = new PageUrls(this, environmentVariables);
        this.setPageUrls(pageUrls);
        //this.setDefaultBaseUrl(url);
    }

    public void waitForAjaxToComplete(Duration timeout) {
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("Timeout must be a positive Duration");
        }
        WebDriverWait localWait = new WebDriverWait(getDriver(), timeout);
        JavascriptExecutor js = (JavascriptExecutor) getDriver();
        try {
            if (!((Boolean) js.executeScript("return typeof jQuery != 'undefined'"))) {
                Boolean isLoaded = (Boolean) js.executeScript("return typeof jQuery !== 'undefined'");
                if (Boolean.TRUE.equals(isLoaded)) {
                    localWait.until(d -> js.executeScript("return jQuery.active==0").equals(true));
                } else {
                    System.out.println("jQuery not available. skipping Ajax wait");
                }
            }
        } catch (TimeoutException e) {
            throw new RuntimeException("Timeout while waiting for AJAX to complete", e);
        } catch (JavascriptException e) {
            throw new RuntimeException("Javascript execution failed during AJAX wait", e);
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error while waiting for AJAX", e);
        }
    }

    public void waitForElementWithText(String partialText, Duration timeout) {
        if (partialText == null || partialText.trim().isEmpty()) {
            throw new IllegalArgumentException("Text to search for must not be null or empty");
        }
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("Timeout must be a positive Duration");
        }
        WebDriverWait localWait = new WebDriverWait(getDriver(), timeout);
        localWait.until(d -> {
            List<WebElement> elements = d.findElements(By.xpath("//*[contains(text(), '" + partialText + "')]"));
            return !elements.isEmpty() && elements.stream().anyMatch(WebElement::isDisplayed);
        });
    }

    public void waitForJavaScriptCondition(String jsCondition, Duration timeout) {
        if (jsCondition == null || jsCondition.trim().isEmpty()) {
            throw new IllegalArgumentException("Javascript condition must not be null or empty");
        }
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("Timeout must be a positive Duration");
        }
        WebDriverWait localWait = new WebDriverWait(getDriver(), timeout);
        JavascriptExecutor js = (JavascriptExecutor) getDriver();
        localWait.until(d -> Boolean.TRUE.equals(
                js.executeScript("return " + jsCondition)));
    }

    public void waitUntilAttributeEquals(WebElementFacade element, String attribute,
                                         String expectedValue, Duration timeout) {
        if (element == null || attribute == null || attribute.isEmpty()
                || expectedValue == null || expectedValue.isEmpty()) {
            throw new IllegalArgumentException("Element, attribute and expected value must not be null or empty");
        }
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("Timeout must be a positive Duration");
        }
        WebDriverWait localWait = new WebDriverWait(getDriver(), timeout);
        localWait.until(ExpectedConditions.attributeToBe(element, attribute, expectedValue));
    }

    public void waitForImagesToLoad(WebElementFacade imageLocator, Duration timeout) {
        if (imageLocator == null) {
            throw new IllegalArgumentException("Image locator must not be null");
        }
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("Timeout must be a positive Duration");
        }
        WebDriverWait localWait = new WebDriverWait(getDriver(), timeout);
        JavascriptExecutor js = (JavascriptExecutor) getDriver();
        localWait.until(d -> {
            return Boolean.TRUE.equals(js.executeScript(
                    "return arguments[0].complete && arguments[0].naturalHeight>0", imageLocator));
        });
    }
}
