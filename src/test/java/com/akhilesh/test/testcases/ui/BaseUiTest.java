package com.akhilesh.test.testcases.ui;

import com.akhilesh.test.dataobjects.ui.UiTestContext;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.core.Serenity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;

@Slf4j
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BaseUiTest extends AbstractUiTest<UiTestContext> {

    @Override
    protected Class<UiTestContext> getTestContextType() {
        return UiTestContext.class;
    }

    @BeforeAll
    public static void setupSerenity() {
        Serenity.throwExceptionsImmediately();
    }

    @Override
    @AfterEach
    public void logDriverDetailsAfterTest() {
        super.logDriverDetailsAfterTest();
        Serenity.getDriver().quit();
    }
}
