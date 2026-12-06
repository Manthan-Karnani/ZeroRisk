package com.zerorisk.auth.lockout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

/**
 * Locks a username for {@link #LOCK_DURATION} after {@link #MAX_FAILED_ATTEMPTS}
 * wrong passwords in a row. When the lock ends the username gets a fresh set of
 * attempts, and the same rule applies again.
 */
@Service
public class LoginAttemptService {

    public static final int MAX_FAILED_ATTEMPTS = 3;
    public static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    private final LoginAttemptRepository attempts;
    private final Clock clock;

    public LoginAttemptService(LoginAttemptRepository attempts, Clock clock) {
        this.attempts = attempts;
        this.clock = clock;
    }

    /** Result of a wrong password: how many tries are left, or until when the username is locked. */
    public record FailedLogin(int attemptsLeft, Instant lockedUntil) {
        public boolean locked() {
            return lockedUntil != null;
        }
    }

    /** Throws {@link AccountLockedException} if the username is locked right now. */
    @Transactional(readOnly = true)
    public void ensureNotLocked(String username) {
        Instant now = clock.instant();
        attempts.findById(key(username))
                .filter(attempt -> attempt.isLockedAt(now))
                .ifPresent(attempt -> {
                    throw lockedUntil(attempt.getLockedUntil());
                });
    }

    /**
     * Counts one wrong password. Returns the outcome instead of throwing, because an
     * exception thrown inside this transaction would roll back the count we just saved.
     */
    @Transactional
    public FailedLogin recordFailure(String username) {
        Instant now = clock.instant();
        String key = key(username);
        LoginAttempt attempt = attempts.findForUpdate(key).orElseGet(() -> new LoginAttempt(key));

        // Another request locked it a moment ago: do not count this one on top.
        if (attempt.isLockedAt(now)) {
            return new FailedLogin(0, attempt.getLockedUntil());
        }

        // Start over if the last lock has ended, or if the earlier mistakes are old
        // (so one typo a month does not add up to a lock-out).
        boolean lockEnded = attempt.getLockedUntil() != null;
        boolean mistakesAreOld = attempt.getLastFailedAt() != null
                && attempt.getLastFailedAt().plus(LOCK_DURATION).isBefore(now);
        if (lockEnded || mistakesAreOld) {
            attempt.reset();
        }

        attempt.recordFailure(now);
        if (attempt.getFailedAttempts() >= MAX_FAILED_ATTEMPTS) {
            attempt.lockUntil(now.plus(LOCK_DURATION));
        }
        // saveAndFlush, so a clash with another request's INSERT shows up here as an
        // exception (AuthService then retries) rather than later, at commit.
        attempts.saveAndFlush(attempt);

        return new FailedLogin(
                Math.max(0, MAX_FAILED_ATTEMPTS - attempt.getFailedAttempts()),
                attempt.getLockedUntil());
    }

    /** A correct password clears the count. */
    @Transactional
    public void recordSuccess(String username) {
        attempts.deleteById(key(username));
    }

    /** Builds the error for a username locked until the given moment. */
    public AccountLockedException lockedUntil(Instant lockedUntil) {
        return new AccountLockedException(Duration.between(clock.instant(), lockedUntil));
    }

    /** "Ravi", " ravi " and "RAVI" are the same account, so they share one counter. */
    private static String key(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }
}
