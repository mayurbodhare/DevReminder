package com.mayur.devreminder_backend.integration.leetcode;

import com.mayur.devreminder_backend.integration.leetcode.dto.LeetCodeContestDto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LeetCodeLiveCheck {

    @Autowired
    private LeetCodeClient leetCodeClient;

    @Test
    void shouldFetchTopTwoContests() {

        // Fetch contests from LeetCode
        List<LeetCodeContestDto> contests =
                leetCodeClient.fetchTopTwoContests();

        // Verify response
        assertNotNull(contests);

        // Print contest details
        for (LeetCodeContestDto contest : contests) {

            assertNotNull(contest.title());
            assertNotNull(contest.titleSlug());
            assertNotNull(contest.startTime());
            assertNotNull(contest.duration());

            assertTrue(contest.duration() > 0);

            Instant startTime =
                    Instant.ofEpochSecond(contest.startTime());

            Instant endTime =
                    startTime.plusSeconds(contest.duration());

            System.out.println("--------------------------------");

            System.out.println("Contest: " + contest.title());

            System.out.println("Slug: " + contest.titleSlug());

            System.out.println("Start Time: " + startTime);

            System.out.println("Duration: " + contest.duration());

            System.out.println("End Time: " + endTime);
        }

        assertFalse(contests.isEmpty());
    }
}