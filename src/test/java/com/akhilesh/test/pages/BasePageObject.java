package com.akhilesh.test.pages;

import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.core.pages.PageObject;
import org.openqa.selenium.WebDriver;

@Slf4j
public class BasePageObject extends PageObject {

    public BasePageObject(WebDriver driver) {
        super(driver);
    }

    private static final String SERENITY_WAIT_PROPERTY = "webdriver.timeouts.implicitlywait";
    private static final int DEFAULT_TIMEOUT = 30000;

}
