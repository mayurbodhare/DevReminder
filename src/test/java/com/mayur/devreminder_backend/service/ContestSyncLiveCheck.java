package com.mayur.devreminder_backend.service;


import com.mayur.devreminder_backend.service.dto.ContestSyncResult;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ContestSyncLiveCheck {

    @Autowired
    private ContestSyncService contestSyncService;

    @Test
    void shouldSynchronizeContests() {

        ContestSyncResult result =
                contestSyncService.syncContests();

        assertNotNull(result);
        assertTrue(result.fetched() > 0);

        System.out.println("\n========== SYNC RESULT ==========");

        System.out.println("Fetched: " + result.fetched());
        System.out.println("Inserted: " + result.inserted());
        System.out.println("Updated: " + result.updated());
        System.out.println("Unchanged: " + result.unchanged());

        System.out.println("=================================\n");
    }
}
