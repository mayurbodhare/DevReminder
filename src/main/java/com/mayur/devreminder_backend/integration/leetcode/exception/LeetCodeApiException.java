package com.mayur.devreminder_backend.integration.leetcode.exception;

public class LeetCodeApiException extends RuntimeException {

    public LeetCodeApiException(String message) {
        super(message);
    }

    public LeetCodeApiException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}
