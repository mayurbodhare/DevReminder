package com.mayur.devreminder_backend.integration.leetcode.dto;

import java.util.List;

public record LeetCodeGraphQlResponse(

        Data data,

        List<GraphQlError> errors

) {

    public record Data(
            List<LeetCodeContestDto> topTwoContests
    ) {
    }

    public record GraphQlError(
            String message
    ) {
    }
}
