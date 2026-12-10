package com.akhilesh.test.unittest.utils.interfaces;

import com.akhilesh.test.utils.interfaces.CheckedSupplier;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CheckedSupplierTest {

    @Test
    void returnsValuesAndPropagatesCheckedExceptions() throws Exception {
        CheckedSupplier<String> supplier = () -> "value";
        assertThat(supplier.get()).isEqualTo("value");

        CheckedSupplier<String> failingSupplier = () -> {
            throw new Exception("expected");
        };
        assertThatThrownBy(failingSupplier::get).isInstanceOf(Exception.class).hasMessage("expected");
    }
}
