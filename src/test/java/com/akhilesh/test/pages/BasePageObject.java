package com.akhilesh.test.pages;

import com.akhilesh.test.utils.AppEnvironmentUtils;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import net.thucydides.core.webdriver.javascript.JavascriptExecutorFacade;
import org.openqa.selenium.WebDriver;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

import static com.akhilesh.test.utils.WebUtils.switchToNewestWindow;

@Slf4j
public class BasePageObject extends BasePage {

    JavascriptExecutorFacade jsExecutor;

    public BasePageObject(WebDriver driver) {
        super(driver);
        this.jsExecutor = new JavascriptExecutorFacade(driver);
    }

    public void closeCurrentWindow() {
        int windowCount = getDriver().getWindowHandles().size();
        if (windowCount < 1) {
            return;
        }
        getDriver().close();
        if (windowCount > 1) {
            switchToNewestWindow();
        }
    }

    public String getPageTitle() {
        return getDriver().getTitle();
    }

    protected Duration getShortWaitTimeout() {
        int waitTime = Integer.parseInt(EnvironmentSpecificConfiguration
                .from(AppEnvironmentUtils.getEnvVariable()).getProperty("webdriver.timeout.short"));
        return Duration.of(waitTime, ChronoUnit.MILLIS);
    }

    protected Duration getMediumWaitTimeout() {
        int waitTime = Integer.parseInt(EnvironmentSpecificConfiguration
                .from(AppEnvironmentUtils.getEnvVariable()).getProperty("webdriver.timeout.medium"));
        return Duration.of(waitTime, ChronoUnit.MILLIS);
    }

    protected Duration getLongWaitTimeout() {
        int waitTime = Integer.parseInt(EnvironmentSpecificConfiguration
                .from(AppEnvironmentUtils.getEnvVariable()).getProperty("webdriver.timeout.long"));
        return Duration.of(waitTime, ChronoUnit.MILLIS);
    }

    protected void executeScript(String script, Object... args) {
        this.jsExecutor.executeScript(script, args);
    }

}
