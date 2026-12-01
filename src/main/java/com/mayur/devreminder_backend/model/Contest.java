package com.mayur.devreminder_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

@Entity
@Table(
        name = "contests",

        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_contests_platform_slug",
                        columnNames = {"platform", "title_slug"}
                )
        },

        indexes = {
                @Index(
                        name = "idx_contests_start_time",
                        columnList = "start_time"
                ),
                @Index(
                        name = "idx_contests_end_time",
                        columnList = "end_time"
                )
        }
)
public class Contest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ContestPlatform platform;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String title;

    @NotBlank
    @Column(name = "title_slug", nullable = false, length = 255)
    private String titleSlug;

    @NotNull
    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Positive
    @Column(name = "duration_seconds", nullable = false)
    private long durationSeconds;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @NotBlank
    @Column(name = "contest_url", nullable = false, length = 500)
    private String contestUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // JPA requires a no-argument constructor
    protected Contest() {
    }

    public Contest(
            ContestPlatform platform,
            String title,
            String titleSlug,
            Instant startTime,
            long durationSeconds,
            String contestUrl,
            String description
    ) {
        this.platform = platform;
        this.title = title;
        this.titleSlug = titleSlug;
        this.startTime = startTime;
        this.durationSeconds = durationSeconds;
        this.contestUrl = contestUrl;
        this.description = description;

        calculateEndTime();
    }

    // Automatically executed before inserting a record
    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        this.createdAt = now;
        this.updatedAt = now;

        calculateEndTime();
    }

    // Automatically executed before updating a record
    @PreUpdate
    protected void onUpdate() {

        this.updatedAt = Instant.now();

        calculateEndTime();
    }

    private void calculateEndTime() {

        if (startTime != null && durationSeconds > 0) {
            this.endTime = startTime.plusSeconds(durationSeconds);
        }
    }


    public void updateDetails(
            String title,
            Instant startTime,
            long durationSeconds,
            String contestUrl,
            String description
    ) {
        this.title = title;
        this.startTime = startTime;
        this.durationSeconds = durationSeconds;
        this.contestUrl = contestUrl;
        this.description = description;

        calculateEndTime();
    }


    // Getters

    public Long getId() {
        return id;
    }

    public ContestPlatform getPlatform() {
        return platform;
    }

    public String getTitle() {
        return title;
    }

    public String getTitleSlug() {
        return titleSlug;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public long getDurationSeconds() {
        return durationSeconds;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public String getContestUrl() {
        return contestUrl;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    // Setters

    public void setPlatform(ContestPlatform platform) {
        this.platform = platform;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setTitleSlug(String titleSlug) {
        this.titleSlug = titleSlug;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
        calculateEndTime();
    }

    public void setDurationSeconds(long durationSeconds) {
        this.durationSeconds = durationSeconds;
        calculateEndTime();
    }

    public void setContestUrl(String contestUrl) {
        this.contestUrl = contestUrl;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
