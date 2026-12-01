package com.mayur.devreminder_backend.service;

import com.mayur.devreminder_backend.integration.leetcode.LeetCodeClient;
import com.mayur.devreminder_backend.integration.leetcode.dto.LeetCodeContestDto;
import com.mayur.devreminder_backend.service.dto.ContestSyncResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContestSyncService {

    private static final Logger log =
            LoggerFactory.getLogger(ContestSyncService.class);

    private final LeetCodeClient leetCodeClient;
    private final ContestPersistenceService persistenceService;

    public ContestSyncService(
            LeetCodeClient leetCodeClient,
            ContestPersistenceService persistenceService
    ) {
        this.leetCodeClient = leetCodeClient;
        this.persistenceService = persistenceService;
    }

    public ContestSyncResult syncContests() {

        log.info("Starting LeetCode contest synchronization");

        // Step 1: Fetch contests from LeetCode
        List<LeetCodeContestDto> contests =
                leetCodeClient.fetchTopTwoContests();

        log.info(
                "Fetched {} contests from LeetCode",
                contests.size()
        );

        // Step 2: Handle empty response
        if (contests.isEmpty()) {

            log.warn(
                    "LeetCode returned an empty contest list. "
                            + "Existing database records will be preserved."
            );

            return new ContestSyncResult(0, 0, 0, 0);
        }

        // Step 3: Persist contests
        ContestSyncResult result =
                persistenceService.saveContests(contests);

        // Step 4: Log synchronization summary
        log.info(
                "Contest synchronization completed. "
                        + "Fetched: {}, Inserted: {}, Updated: {}, Unchanged: {}",
                result.fetched(),
                result.inserted(),
                result.updated(),
                result.unchanged()
        );

        return result;
    }
}
