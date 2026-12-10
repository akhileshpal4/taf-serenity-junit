package com.akhilesh.test.unittest.utils;

import com.akhilesh.test.utils.SerenityPropertyHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class SerenityPropertyHelperTest {

    private static final String PROPERTY = "unit.test.serenity.property";
    private String previousValue;

    @AfterEach
    void restoreProperty() {
        if (previousValue == null) {
            System.clearProperty(PROPERTY);
        } else {
            System.setProperty(PROPERTY, previousValue);
        }
    }

    @Test
    void readsConfiguredPropertiesAndSystemProperty() {
        previousValue = System.getProperty(PROPERTY);
        Properties properties = SerenityPropertyHelper.getProperties();
        assertThat(properties).isNotNull();
        assertThat(SerenityPropertyHelper.getProperty("webdriver.driver")).isEqualTo("chrome");
    }

    @Test
    void prefersSystemPropertyAndStoresProvidedDefaultWhenMissing() {
        previousValue = System.getProperty(PROPERTY);
        System.setProperty(PROPERTY, "system-value");
        assertThat(SerenityPropertyHelper.getPropertyWithSerenityDefault(PROPERTY, "fallback"))
                .isEqualTo("system-value");

        System.clearProperty(PROPERTY);
        assertThat(SerenityPropertyHelper.getPropertyWithSerenityDefault(PROPERTY, "fallback"))
                .isEqualTo("fallback");
        assertThat(System.getProperty(PROPERTY)).isEqualTo("fallback");
    }

    @Test
    void returnsNullWhenNoPropertyOrDefaultExists() {
        previousValue = System.getProperty(PROPERTY);
        System.clearProperty(PROPERTY);

        assertThat(SerenityPropertyHelper.getPropertyWithSerenityDefault(PROPERTY)).isNull();
    }
}
