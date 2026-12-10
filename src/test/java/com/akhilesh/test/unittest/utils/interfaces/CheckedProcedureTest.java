package com.akhilesh.test.unittest.utils.interfaces;

import com.akhilesh.test.utils.interfaces.CheckedProcedure;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CheckedProcedureTest {

    @Test
    void supportsCheckedExceptionsAndExecutesAction() throws Exception {
        int[] calls = {0};
        CheckedProcedure procedure = () -> calls[0]++;

        procedure.invoke();

        assertThat(calls[0]).isEqualTo(1);
        CheckedProcedure failingProcedure = () -> {
            throw new Exception("expected");
        };
        assertThatThrownBy(failingProcedure::invoke).isInstanceOf(Exception.class).hasMessage("expected");
    }
}
