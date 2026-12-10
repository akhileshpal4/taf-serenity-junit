package com.akhilesh.test.testcases.ui;

import com.akhilesh.test.dataobjects.ui.UiTestContext;
import com.akhilesh.test.extensions.TagProcessingExtension;
import com.akhilesh.test.extensions.TaggedTestExecutionHandler;
import com.akhilesh.test.testcases.common.TestDataAcceptor;
import com.akhilesh.test.utils.controllers.DataProvider;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.annotations.Managed;
import net.serenitybdd.core.Serenity;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.Stream;

@Slf4j
@ExtendWith(SerenityJUnit5Extension.class)
@ExtendWith(TaggedTestExecutionHandler.class)
@ExtendWith(TagProcessingExtension.class)
public class BaseUiTest implements TestDataAcceptor {
    protected static final String TEST_DATA_SOURCE = "testDataSource";
    public static final Logger logger = LoggerFactory.getLogger(BaseUiTest.class);

    @Managed
    protected WebDriver driver;

    @BeforeAll
    public static void setupSerenity() {
        Serenity.throwExceptionsImmediately();
    }

    @AfterEach
    public void restartBrowser() {
        Serenity.getDriver().quit();
    }

    @Override
    public String resolveTestDataFileName() {
        return resolveTestDataFileName(StringUtils.EMPTY);
    }

    @Override
    public String resolveTestDataFileName(String fileSuffix) {
        return DataProvider.resolveTestDataFilePath(this.getClass(), fileSuffix);
    }

    protected Stream<Arguments> loadTestData() {
        return this.loadTestData(UiTestContext.class, this.resolveTestDataFileName());
    }

    protected Stream<Arguments> loadTestData(String fileSuffix) {
        return this.loadTestData(UiTestContext.class, this.resolveTestDataFileName(fileSuffix));
    }

    protected <TContext extends UiTestContext> Stream<Arguments> loadTestData(Class<TContext> type, String... fileNames) {
        return DataProvider.readContextData(type, this.getReplacementTokensMap(), fileNames)
                .map(ctx -> Arguments.arguments(Named.named(ctx.getName(), ctx)));
    }
}
