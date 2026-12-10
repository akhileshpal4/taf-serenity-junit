package com.akhilesh.test.unittest.utils.constants;

import com.akhilesh.test.utils.constants.AppEnvironment;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AppEnvironmentTest {

    @Test
    void resolvesEnvironmentNamesCaseInsensitively() {
        assertThat(AppEnvironment.of("dev")).isEqualTo(AppEnvironment.DEV);
        assertThat(AppEnvironment.of("PREPROD")).isEqualTo(AppEnvironment.PREPROD);
        assertThat(AppEnvironment.of("not-an-environment")).isEqualTo(AppEnvironment.UNDEFINED);
        assertThat(AppEnvironment.of(null)).isEqualTo(AppEnvironment.UNDEFINED);
    }

    @Test
    void distinguishesDefinedEnvironmentsAndUsesFallback() {
        assertThat(AppEnvironment.DEV.isDefined()).isTrue();
        assertThat(AppEnvironment.UNDEFINED.isDefined()).isFalse();
        assertThat(AppEnvironment.DEV.orElse(AppEnvironment.UAT)).isEqualTo(AppEnvironment.DEV);
        assertThat(AppEnvironment.UNDEFINED.orElse(AppEnvironment.UAT)).isEqualTo(AppEnvironment.UAT);
    }
}
