package com.akhilesh.test.testcases.api;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.endpoints.common.AbstractEndpoint;
import com.akhilesh.test.extensions.TagProcessingExtension;
import com.akhilesh.test.extensions.TaggedTestExecutionHandler;
import com.akhilesh.test.testcases.common.TestDataAcceptor;
import com.akhilesh.test.utils.controllers.DataProvider;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.core.Serenity;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

import java.util.Objects;
import java.util.stream.Stream;

@Slf4j
@ExtendWith(SerenityJUnit5Extension.class)
@ExtendWith(TaggedTestExecutionHandler.class)
@ExtendWith(TagProcessingExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseApiTest implements TestDataAcceptor {
    protected static final String TEST_DATA_SOURCE = "loadTestData";
    protected static final String POSITIVE = "Positive";
    protected static final String NEGATIVE = "Negative";
    protected static final String TEST_DS_POSITIVE = TEST_DATA_SOURCE + POSITIVE;
    protected static final String TEST_DS_NEGATIVE = TEST_DATA_SOURCE + NEGATIVE;

    @BeforeAll
    public static void setupSerenity() {
        Serenity.throwExceptionsImmediately();
    }

    @Override
    public String resolveTestDataFileName() {
        return this.resolveTestDataFileName(StringUtils.EMPTY);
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
    protected Stream<Arguments> loadTestData(String fileSuffix) {
        return loadTestData(ApiTestContext.class, resolveTestDataFileName(fileSuffix));
    }

    protected Stream<Arguments> loadTestDataPositive() {
        return this.loadTestData(POSITIVE);
    }

    protected Stream<Arguments> loadTestDataNegative() {
        return this.loadTestData(NEGATIVE);
    }

    protected abstract AbstractEndpoint getEndpointUnderTest();

    protected <TContext extends ApiTestContext> Stream<Arguments> loadTestData(Class<TContext> type, String... fileNames) {
        AbstractEndpoint endpoint = this.getEndpointUnderTest();
        Objects.requireNonNull(endpoint, "The 'Endpoint Under Test' cannot be NULL");
        Stream<TContext> result = DataProvider.readContextData(type, this.getReplacementTokensMap(), fileNames);

        return result
                .peek(tuple -> tuple.setName("%s %s".formatted(tuple.getHttpMethod() != null
                        ? endpoint.toString().replace("UNDEF", tuple.getHttpMethod().name())
                        : endpoint.toString(), tuple.getName())))
                .map(Arguments::arguments);
    }

}
