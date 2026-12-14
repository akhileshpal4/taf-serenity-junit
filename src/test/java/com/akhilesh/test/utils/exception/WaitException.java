package com.akhilesh.test.utils.exception;

public class WaitException extends BaseAutomationException {
    public WaitException(String message) {
        super(message, "WAIT_ERROR");
    }

    public WaitException(String message, Throwable cause) {
        super(message, "WAIT_ERROR", cause);
    }

    public static class InvalidPageLoadException extends WaitException {
        private static final String INVALID_PAGE_LOAD = "Invalid page has been loaded.";

        public InvalidPageLoadException() {
            super(INVALID_PAGE_LOAD);
        }

        public InvalidPageLoadException(Throwable cause) {
            super(INVALID_PAGE_LOAD, cause);
        }
    }
}
