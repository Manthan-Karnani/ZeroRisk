package com.zerorisk.news;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Single-row table: what the news fetcher must remember across backend restarts
 * (last call time, today's call count, ...). Kept in MySQL so a restart never resets the counter.
 */
@Entity
@Table(name = "news_fetch_state")
public class NewsFetchState {

    public static final int SINGLETON_ID = 1;

    @Id
    private Integer id = SINGLETON_ID;

    /** When we last called the provider, successful or not. */
    @Column(name = "last_attempt_at")
    Instant lastAttemptAt;

    /** When a call last succeeded: shown on the page as "Updated ...". */
    @Column(name = "last_success_at")
    Instant lastSuccessAt;

    /** The IST day that {@link #callsToday} counts. */
    @Column(name = "counter_date")
    LocalDate counterDate;

    /** Calls made on {@link #counterDate}. Counted before each call, so failed calls count too. */
    @Column(name = "calls_today", nullable = false)
    int callsToday;

    /** The provider said its limit was reached on this IST day: no more calls until the next day. */
    @Column(name = "blocked_on")
    LocalDate blockedOn;

    /** The IST day the stored articles belong to; when today differs, they are deleted. */
    @Column(name = "news_date")
    LocalDate newsDate;

    public Instant getLastSuccessAt() { return lastSuccessAt; }
    public int getCallsToday() { return callsToday; }
    public LocalDate getCounterDate() { return counterDate; }
    public LocalDate getBlockedOn() { return blockedOn; }
}
