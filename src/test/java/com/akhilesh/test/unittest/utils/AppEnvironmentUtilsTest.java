package com.akhilesh.test.unittest.utils;

import com.akhilesh.test.utils.AppEnvironmentUtils;
import com.akhilesh.test.utils.constants.AppEnvironment;
import com.akhilesh.test.utils.constants.ConfigurationKeys;
import net.thucydides.model.util.EnvironmentVariables;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AppEnvironmentUtilsTest {

    private String previousEnvironment;

    @BeforeEach
    void resetEnvironmentCache() throws ReflectiveOperationException {
        previousEnvironment = System.getProperty(ConfigurationKeys.ENVIRONMENT);
        resetCachedEnvironment();
    }

    @AfterEach
    void restoreEnvironment() throws ReflectiveOperationException {
        if (previousEnvironment == null) {
            System.clearProperty(ConfigurationKeys.ENVIRONMENT);
        } else {
            System.setProperty(ConfigurationKeys.ENVIRONMENT, previousEnvironment);
        }
        resetCachedEnvironment();
    }

    @Test
    void resolvesAndCachesConfiguredEnvironment() {
        System.setProperty(ConfigurationKeys.ENVIRONMENT, "uAt");

        assertThat(AppEnvironmentUtils.tryGetEnvironment()).isEqualTo(AppEnvironment.UAT);
        System.setProperty(ConfigurationKeys.ENVIRONMENT, "PROD");
        assertThat(AppEnvironmentUtils.getEnvironment()).isEqualTo(AppEnvironment.UAT);
    }

    @Test
    void returnsUndefinedForUnknownOrMissingEnvironment() {
        System.setProperty(ConfigurationKeys.ENVIRONMENT, "unknown");

        assertThat(AppEnvironmentUtils.tryGetEnvironment()).isEqualTo(AppEnvironment.UNDEFINED);
        assertThatThrownBy(AppEnvironmentUtils::getEnvironment)
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("-Denvironment");
    }

    @Test
    void providesEnvironmentVariablesInstance() {
        EnvironmentVariables first = AppEnvironmentUtils.getEnvVariable();

        assertThat(first).isNotNull();
        assertThat(AppEnvironmentUtils.getEnvVariable()).isSameAs(first);
    }

    private void resetCachedEnvironment() throws ReflectiveOperationException {
        Field environment = AppEnvironmentUtils.class.getDeclaredField("environment");
        environment.setAccessible(true);
        environment.set(null, AppEnvironment.UNDEFINED);

        Field environmentVariables = AppEnvironmentUtils.class.getDeclaredField("environmentVariables");
        environmentVariables.setAccessible(true);
        environmentVariables.set(null, null);
    }
}
