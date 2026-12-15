package com.akhilesh.test.testcases.ui;

import com.akhilesh.test.dataobjects.common.BaseTestContext;
import com.akhilesh.test.extensions.TagProcessingExtension;
import com.akhilesh.test.extensions.TaggedTestExecutionHandler;
import com.akhilesh.test.testcases.common.TestDataAcceptor;
import com.akhilesh.test.utils.DriverUtils;
import com.akhilesh.test.utils.controllers.DataProvider;
import groovy.util.logging.Slf4j;
import net.serenitybdd.annotations.Managed;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import net.thucydides.core.webdriver.WebDriverFacade;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.openqa.selenium.WebDriver;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

@Slf4j
@ExtendWith(SerenityJUnit5Extension.class)
@ExtendWith(TaggedTestExecutionHandler.class)
@ExtendWith(TagProcessingExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class AbstractUiTest<TContext extends BaseTestContext> implements TestDataAcceptor {
    @Managed
    protected WebDriver driver;

    protected static final String TEST_DATA_SOURCE = "loadTestData";

    private static final AtomicBoolean DRIVER_DETAILS_LOGGED = new AtomicBoolean(false);

    protected abstract Class<TContext> getTestContextType();

    @AfterEach
    public void logDriverDetailsAfterTest() {
        if (driver instanceof WebDriverFacade facade
                && facade.isInstantiated()
                && DRIVER_DETAILS_LOGGED.compareAndSet(false, true)) {
            DriverUtils.printDriverDetails();
        }
    }

    @Override
    public String resolveTestDataFileName() {
        return resolveTestDataFileName(StringUtils.EMPTY);
    }

    @Override
    public String resolveTestDataFileName(String fileSuffix) {
        return DataProvider.resolveTestDataFileName(this.getClass(), fileSuffix);
    }

    @SuppressWarnings("unused")
    protected Stream<Arguments> loadTestData() {
        return loadTestData(StringUtils.EMPTY);
    }

    @SuppressWarnings("unused")
    protected Stream<Arguments> loadTestData(String fileNameSuffix) {
        return loadTestData(getTestContextType(), resolveTestDataFileName(fileNameSuffix));
    }

    protected <T extends TContext> Stream<Arguments> loadTestData(Class<TContext> type, String... fileNames) {
        return DataProvider.readContextData(type, getReplacementTokensMap(), fileNames)
                .map(Arguments::arguments);
    }
}
