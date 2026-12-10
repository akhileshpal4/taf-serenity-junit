package com.akhilesh.test.unittest.utils.controllers;

import com.akhilesh.test.utils.controllers.MethodInvoker;
import com.akhilesh.test.utils.interfaces.CheckedProcedure;
import com.akhilesh.test.utils.interfaces.CheckedSupplier;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MethodInvokerTest {

    @Test
    void safelyInvokesSupplierAndProcedureOrReturnsFallback() {
        assertThat(MethodInvoker.invokeSafely(() -> "result")).isEqualTo("result");
        assertThat(MethodInvoker.invokeSafely((CheckedSupplier<String>) () -> {
            throw new Exception("expected");
        })).isNull();
        assertThat(MethodInvoker.invokeSafely((CheckedSupplier<String>) null)).isNull();

        int[] calls = {0};
        assertThat(MethodInvoker.invokeSafely((CheckedProcedure) () -> calls[0]++)).isTrue();
        assertThat(calls[0]).isEqualTo(1);
        assertThat(MethodInvoker.invokeSafely((CheckedProcedure) () -> {
            throw new Exception("expected");
        })).isFalse();
        assertThat(MethodInvoker.invokeSafely((CheckedProcedure) null)).isFalse();
    }

    @Test
    void invokesProcedureOnlyWhenCheckerPasses() throws Exception {
        int[] calls = {0};
        new MethodInvoker(() -> true).invokeConditionally(() -> calls[0]++);
        new MethodInvoker(() -> false).invokeConditionally(() -> calls[0]++);
        new MethodInvoker(null).invokeConditionally(() -> calls[0]++);

        assertThat(calls[0]).isEqualTo(2);
        assertThatThrownBy(() -> new MethodInvoker(() -> true).invokeConditionally(null))
                .isInstanceOf(NullPointerException.class);
    }
}
