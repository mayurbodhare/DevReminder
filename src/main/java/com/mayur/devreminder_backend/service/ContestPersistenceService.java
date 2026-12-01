package com.mayur.devreminder_backend.service;


import com.mayur.devreminder_backend.model.Contest;
import com.mayur.devreminder_backend.model.ContestPlatform;
import com.mayur.devreminder_backend.repository.ContestRepository;
import com.mayur.devreminder_backend.integration.leetcode.dto.LeetCodeContestDto;
import com.mayur.devreminder_backend.service.dto.ContestSyncResult;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ContestPersistenceService {

    private final ContestRepository contestRepository;

    public ContestPersistenceService(
            ContestRepository contestRepository
    ) {
        this.contestRepository = contestRepository;
    }

    @Transactional
    public ContestSyncResult saveContests(
            List<LeetCodeContestDto> contestDtos
    ) {

        int inserted = 0;
        int updated = 0;
        int unchanged = 0;

        List<Contest> contestsToSave = new ArrayList<>();

        for (LeetCodeContestDto dto : contestDtos) {

            // Validate incoming contest data
            validateContest(dto);

            // Convert Unix timestamp to Instant
            Instant startTime =
                    Instant.ofEpochSecond(dto.startTime());

            long durationSeconds = dto.duration();

            // Construct contest URL
            String contestUrl =
                    "https://leetcode.com/contest/"
                            + dto.titleSlug() + "/";

            // Check whether contest already exists
            var existingContest =
                    contestRepository.findByPlatformAndTitleSlug(
                            ContestPlatform.LEETCODE,
                            dto.titleSlug()
                    );

            if (existingContest.isPresent()) {

                Contest contest = existingContest.get();

                // Check whether any details have changed
                boolean hasChanges =
                        !contest.getTitle().equals(dto.title())
                                || !contest.getStartTime().equals(startTime)
                                || contest.getDurationSeconds() != durationSeconds
                                || !contest.getContestUrl().equals(contestUrl);

                if (hasChanges) {

                    contest.updateDetails(
                            dto.title(),
                            startTime,
                            durationSeconds,
                            contestUrl,
                            null
                    );

                    contestsToSave.add(contest);
                    updated++;

                } else {

                    unchanged++;
                }

            } else {

                // Create a new contest
                Contest contest = new Contest(
                        ContestPlatform.LEETCODE,
                        dto.title(),
                        dto.titleSlug(),
                        startTime,
                        durationSeconds,
                        contestUrl,
                        null
                );

                contestsToSave.add(contest);
                inserted++;
            }
        }

        // Save new and modified contests together
        contestRepository.saveAll(contestsToSave);

        return new ContestSyncResult(
                contestDtos.size(),
                inserted,
                updated,
                unchanged
        );
    }

    private void validateContest(LeetCodeContestDto dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Contest data cannot be null"
            );
        }

        if (dto.title() == null || dto.title().isBlank()) {
            throw new IllegalArgumentException(
                    "Contest title cannot be empty"
            );
        }

        if (dto.titleSlug() == null || dto.titleSlug().isBlank()) {
            throw new IllegalArgumentException(
                    "Contest slug cannot be empty"
            );
        }

        if (dto.startTime() == null || dto.startTime() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid contest start time"
            );
        }

        if (dto.duration() == null || dto.duration() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid contest duration"
            );
        }
    }
}
