package com.akhilesh.test.unittest.utils.constants;

import com.akhilesh.test.utils.constants.ConfigurationKeys;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConfigurationKeysTest {

    @Test
    void exposesConfigurationPropertyNames() {
        assertThat(ConfigurationKeys.ENVIRONMENT).isEqualTo("environment");
        assertThat(ConfigurationKeys.DATA_TAGS).isEqualTo("dataTags");
    }
}
