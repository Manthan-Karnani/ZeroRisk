package com.zerorisk.auth.lockout;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/** The "try again in N minutes" wording and the Retry-After value. No Spring needed. */
class AccountLockedExceptionTest {

    @ParameterizedTest(name = "{0}s left -> \"{1}\", Retry-After {2}")
    @CsvSource({
            // seconds left, minutes shown, Retry-After
            "900, 15 minutes, 900",   // just locked
            "899, 15 minutes, 899",   // 14:59 rounds UP to 15, never down
            "841, 15 minutes, 841",
            "840, 14 minutes, 840",   // exactly 14:00
            "120, 2 minutes,  120",
            "61,  2 minutes,  61",
            "60,  1 minute,   60",    // singular
            "1,   1 minute,   1",     // last second: never "0 minutes"
            "0,   1 minute,   1",     // Retry-After is never 0
            "-5,  1 minute,   1",     // clock moved past the end: still a sane answer
    })
    void messageAndRetryAfter(long secondsLeft, String shown, long retryAfter) {
        AccountLockedException e = new AccountLockedException(Duration.ofSeconds(secondsLeft));

        assertThat(e.getMessage())
                .isEqualTo("Too many failed sign-in attempts. Please try again in " + shown.trim() + ".");
        assertThat(e.getRetryAfterSeconds()).isEqualTo(retryAfter);
    }
}
