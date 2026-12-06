package com.zerorisk.auth.lockout;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

import java.time.Instant;

/**
 * Failed sign-in attempts for one username.
 *
 * Kept in its own table (not on {@code users}) and keyed by the lower-cased username
 * rather than a user id, so that usernames that do not exist are counted and locked
 * exactly like real ones. Otherwise an attacker could tell which usernames exist by
 * noticing which ones never get locked.
 */
@Entity
@Table(name = "login_attempts")
public class LoginAttempt implements Persistable<String> {

    @Id
    @Column(length = 50)
    private String username;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "last_failed_at")
    private Instant lastFailedAt;

    /** Set while the username is locked; null otherwise. */
    @Column(name = "locked_until")
    private Instant lockedUntil;

    /**
     * True only for a row created in this request. It makes save() do a plain INSERT,
     * which fails if another request created the same row a moment earlier. Without it,
     * Spring would "merge" and silently overwrite the other request's count.
     */
    @Transient
    private boolean isNew = true;

    protected LoginAttempt() {
        // for JPA
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        isNew = false;
    }

    @Override
    public String getId() {
        return username;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    LoginAttempt(String username) {
        this.username = username;
    }

    boolean isLockedAt(Instant now) {
        return lockedUntil != null && now.isBefore(lockedUntil);
    }

    void reset() {
        failedAttempts = 0;
        lastFailedAt = null;
        lockedUntil = null;
    }

    void recordFailure(Instant now) {
        failedAttempts++;
        lastFailedAt = now;
    }

    void lockUntil(Instant until) {
        lockedUntil = until;
    }

    int getFailedAttempts() {
        return failedAttempts;
    }

    Instant getLastFailedAt() {
        return lastFailedAt;
    }

    Instant getLockedUntil() {
        return lockedUntil;
    }
}
