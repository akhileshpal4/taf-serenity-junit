package com.akhilesh.test.unittest.utils;

import com.akhilesh.test.utils.StringUtilities;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class StringUtilitiesTest {

    @Test
    void resolvesMultipleTokens() {
        assertThat(StringUtilities.resolveToken("Hello ${FIRST} ${LAST}", Map.of(
                "FIRST", "Ada", "LAST", "Lovelace")))
                .isEqualTo("Hello Ada Lovelace");
    }

    @Test
    void leavesInputUnchangedWhenNoReplacementCanBeApplied() {
        assertThat(StringUtilities.resolveToken(null, Map.of())).isEmpty();
        assertThat(StringUtilities.resolveToken("  ", Map.of("NAME", "Ada"))).isEqualTo("  ");
        assertThat(StringUtilities.resolveToken("Hello ${NAME}", null)).isEqualTo("Hello ${NAME}");
        assertThat(StringUtilities.resolveToken("Hello ${NAME}", Map.of())).isEqualTo("Hello ${NAME}");
    }
}
