package com.mayur.devreminder_backend.service.dto;

public record ContestSyncResult(
        int fetched,
        int inserted,
        int updated,
        int unchanged
) {
}
