package com.akhilesh.test.unittest.utils.controllers;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.testcases.api.petstoreswaggeriov2.PetPetIdFuncTest;
import com.akhilesh.test.utils.AppEnvironmentUtils;
import com.akhilesh.test.utils.constants.AppEnvironment;
import com.akhilesh.test.utils.constants.ConfigurationKeys;
import com.akhilesh.test.utils.controllers.DataProvider;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class DataProviderTest {

    @Test
    void readsContextDataFromResourceFiles() {
        List<ApiTestContext> contexts = DataProvider.readListFromFile(
                "testdata/dev/api/petstoreswaggeriov2/PetPetIdFuncTestPositive.json",
                ApiTestContext.class);

        assertThat(contexts).hasSize(2);
        assertThat(contexts.get(0).getName()).isEqualTo("Valid Pet ID - Existing Pet");
        assertThat(contexts.get(0).getPetId()).isEqualTo("1");
    }

    @Test
    void returnsEmptyStreamWhenNoFileNamesAreProvided() {
        Stream<ApiTestContext> noNames = DataProvider.readContextData(ApiTestContext.class, null);
        Stream<ApiTestContext> blankNames = DataProvider.readContextData(
                ApiTestContext.class, null, "", "  ");

        assertThat(noNames).isEmpty();
        assertThat(blankNames).isEmpty();
    }

    @Test
    void resolvesTestDataPathFromTestClassAndSuffix() throws ReflectiveOperationException {
        String previousEnvironment = System.getProperty(ConfigurationKeys.ENVIRONMENT);
        Field cachedEnvironment = AppEnvironmentUtils.class.getDeclaredField("environment");
        cachedEnvironment.setAccessible(true);
        try {
            System.setProperty(ConfigurationKeys.ENVIRONMENT, "DEV");
            cachedEnvironment.set(null, AppEnvironment.UNDEFINED);
            String path = DataProvider.resolveTestDataFileName(PetPetIdFuncTest.class, "Positive");

            String normalizedPath = path.replace('\\', '/').replace(".null/", "/");

            assertThat(normalizedPath)
                    .endsWith("api/petstoreswaggeriov2/PetPetIdFuncTestPositive.json");
        } finally {
            if (previousEnvironment == null) {
                System.clearProperty(ConfigurationKeys.ENVIRONMENT);
            } else {
                System.setProperty(ConfigurationKeys.ENVIRONMENT, previousEnvironment);
            }
            cachedEnvironment.set(null, AppEnvironment.UNDEFINED);
        }
    }
}
