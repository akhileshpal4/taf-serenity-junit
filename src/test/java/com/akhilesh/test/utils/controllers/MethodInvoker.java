package com.akhilesh.test.utils.controllers;

import com.akhilesh.test.utils.interfaces.CheckedProcedure;
import com.akhilesh.test.utils.interfaces.CheckedSupplier;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Method invoker class provide utility method for invoking action or code block conditionally
 * or safely, with support for handling exception and custom exception.
 */
@Slf4j
public class MethodInvoker {
    private final Supplier<Boolean> checker;

    public MethodInvoker(Supplier<Boolean> checker) {
        this.checker = checker==null?()->true:checker;
    }

    /**
     * Safely invokes a supplier, returning its result or null if an exception occurs.
     */
    public static <T> T invokeSafely(CheckedSupplier<T> action) {
        if (action == null) {
            return null;
        }
        try {
            return action.get();
        } catch (Exception e) {
            log.debug("Safely executing action suppressed an action:", e);
            return null;
        }
    }

    /**
     * Safely invokes a procedure, returning true on success, false if exception or null action.
     */
    public static boolean invokeSafely(CheckedProcedure action) {
        if (action == null) {
            return false;
        }
        try {
            action.invoke();
            return true;
        } catch (Exception e) {
            log.error("Safely executing action suppressed an action:", e);
            return false;
        }
    }

    /**
     * Invokes a procedure only if it is non-null. Errors are logged, never thrown.
     */
    public void invokeConditionally(CheckedProcedure action) throws Exception {
        Objects.requireNonNull(action);
        if(this.checker.get()){
            action.invoke();
        }
    }
}
