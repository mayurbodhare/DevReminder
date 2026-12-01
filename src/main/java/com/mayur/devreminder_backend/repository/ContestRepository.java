package com.mayur.devreminder_backend.repository;

import com.mayur.devreminder_backend.model.Contest;
import com.mayur.devreminder_backend.model.ContestPlatform;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ContestRepository
        extends JpaRepository<Contest, Long> {

    // Find a contest using its platform and unique slug
    Optional<Contest> findByPlatformAndTitleSlug(
            ContestPlatform platform,
            String titleSlug
    );

    // Check whether a contest already exists
    boolean existsByPlatformAndTitleSlug(
            ContestPlatform platform,
            String titleSlug
    );

    // Find upcoming contests
    List<Contest> findByStartTimeAfterOrderByStartTimeAsc(
            Instant now
    );

    // Find contests which have not completed yet
    List<Contest> findByEndTimeAfterOrderByEndTimeAsc(
            Instant now
    );

    // Find the next contest that will finish
    Optional<Contest> findFirstByEndTimeAfterOrderByEndTimeAsc(
            Instant now
    );
}
