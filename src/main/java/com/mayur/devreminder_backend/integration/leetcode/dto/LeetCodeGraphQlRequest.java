package com.mayur.devreminder_backend.integration.leetcode.dto;

public record LeetCodeGraphQlRequest(
        String query,
        String operationName
) {
}
