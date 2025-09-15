package com.akhilesh.test.utils.interfaces;

@FunctionalInterface
public interface CheckedSupplier<T> {
    T get() throws Exception;
}

