package com.zerorisk.auth.lockout;

import java.time.Duration;

public class AccountLockedException extends RuntimeException {

    private final long retryAfterSeconds;

    public AccountLockedException(Duration remaining) {
        super(buildMessage(remaining));
        this.retryAfterSeconds = Math.max(1, remaining.toSeconds());
    }

    /** Seconds until the lock ends; sent to the browser in the Retry-After header. */
    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }

    private static String buildMessage(Duration remaining) {
        // Round up, so "14 min 10 s" left is shown as 15 minutes, never as 0.
        long minutes = Math.max(1, (remaining.toSeconds() + 59) / 60);
        return "Too many failed sign-in attempts. Please try again in "
                + minutes + (minutes == 1 ? " minute." : " minutes.");
    }
}
