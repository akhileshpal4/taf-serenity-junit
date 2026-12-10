package com.akhilesh.test.unittest.utils;

import com.akhilesh.test.utils.EnumUtils;
import com.akhilesh.test.utils.constants.AppEnvironment;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EnumUtilsTest {

    @Test
    void returnsEnumConstantsInDeclarationOrder() {
        assertThat(EnumUtils.getNames(AppEnvironment.class))
                .containsExactly(AppEnvironment.DEV, AppEnvironment.UAT, AppEnvironment.PREPROD,
                        AppEnvironment.PROD, AppEnvironment.UNDEFINED);
    }

    @Test
    void findsEnumConstantWithoutCaseSensitivity() {
        assertThat(EnumUtils.fromText("pRePrOd", AppEnvironment.class))
                .contains(AppEnvironment.PREPROD);
    }

    @Test
    void returnsEmptyForBlankOrUnknownName() {
        assertThat(EnumUtils.fromText(" ", AppEnvironment.class)).isEmpty();
        assertThat(EnumUtils.fromText("staging", AppEnvironment.class)).isEmpty();
    }
}
