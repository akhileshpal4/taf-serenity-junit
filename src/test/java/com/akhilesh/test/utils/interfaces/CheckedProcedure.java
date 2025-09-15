package com.akhilesh.test.utils.interfaces;

@FunctionalInterface
public interface CheckedProcedure {
    void invoke() throws Exception;
}

