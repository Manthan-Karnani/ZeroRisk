package com.zerorisk.auth.lockout;

import com.zerorisk.auth.lockout.LoginAttemptService.FailedLogin;
import com.zerorisk.support.MutableClock;
import com.zerorisk.support.TestClockConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.Duration;
import java.time.Instant;

import static com.zerorisk.support.MutableClock.START;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The lock-out rules, tested directly against the service and the database row. */
@SpringBootTest
@Import(TestClockConfig.class)
class LoginAttemptServiceTest {

    private static final Instant LOCK_END = START.plus(Duration.ofMinutes(15));

    @Autowired
    private LoginAttemptService service;

    @Autowired
    private LoginAttemptRepository repository;

    @Autowired
    private MutableClock clock;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        clock.reset();
    }

    private void failThreeTimes(String username) {
        for (int i = 0; i < 3; i++) service.recordFailure(username);
    }

    private LoginAttempt row(String key) {
        return repository.findById(key).orElseThrow();
    }

    @Test
    void countsDownThenLocksOnTheThird() {
        FailedLogin first = service.recordFailure("ravi");
        FailedLogin second = service.recordFailure("ravi");
        FailedLogin third = service.recordFailure("ravi");

        assertThat(first.attemptsLeft()).isEqualTo(2);
        assertThat(first.locked()).isFalse();
        assertThat(second.attemptsLeft()).isEqualTo(1);
        assertThat(second.locked()).isFalse();
        assertThat(third.attemptsLeft()).isZero();
        assertThat(third.lockedUntil()).isEqualTo(LOCK_END);
    }

    @Test
    void savesTheRightValuesInTheDatabase() {
        failThreeTimes("ravi");

        LoginAttempt saved = row("ravi");
        assertThat(saved.getFailedAttempts()).isEqualTo(3);
        assertThat(saved.getLastFailedAt()).isEqualTo(START);
        assertThat(saved.getLockedUntil()).isEqualTo(LOCK_END);
    }

    @Test
    void notLockedBeforeAnyMistake() {
        assertThatCode(() -> service.ensureNotLocked("ravi")).doesNotThrowAnyException();
    }

    @Test
    void notLockedAfterTwoMistakes() {
        service.recordFailure("ravi");
        service.recordFailure("ravi");

        assertThatCode(() -> service.ensureNotLocked("ravi")).doesNotThrowAnyException();
    }

    @Test
    void stillLockedOneSecondBeforeTheEnd() {
        failThreeTimes("ravi");
        clock.set(LOCK_END.minusSeconds(1));

        assertThatThrownBy(() -> service.ensureNotLocked("ravi"))
                .isInstanceOf(AccountLockedException.class)
                .hasMessage("Too many failed sign-in attempts. Please try again in 1 minute.")
                .extracting(e -> ((AccountLockedException) e).getRetryAfterSeconds())
                .isEqualTo(1L);
    }

    @Test
    void unlockedExactlyAt15Minutes() {
        failThreeTimes("ravi");
        clock.set(LOCK_END);

        assertThatCode(() -> service.ensureNotLocked("ravi")).doesNotThrowAnyException();
    }

    @Test
    void mistakesWhileLockedDoNotExtendTheLock() {
        failThreeTimes("ravi");
        clock.advance(Duration.ofMinutes(5));

        FailedLogin extra = service.recordFailure("ravi");

        assertThat(extra.locked()).isTrue();
        assertThat(extra.lockedUntil()).isEqualTo(LOCK_END);
        assertThat(row("ravi").getFailedAttempts()).isEqualTo(3);
    }

    @Test
    void afterTheLockEndsTheCountStartsFromZero() {
        failThreeTimes("ravi");
        clock.set(LOCK_END);

        FailedLogin next = service.recordFailure("ravi");

        assertThat(next.attemptsLeft()).isEqualTo(2);
        assertThat(next.locked()).isFalse();
        assertThat(row("ravi").getLockedUntil()).isNull();
    }

    @Test
    void secondLockLastsAnother15MinutesFromTheNewMistake() {
        failThreeTimes("ravi");
        clock.set(LOCK_END.plus(Duration.ofMinutes(2)));
        Instant secondRoundStart = clock.instant();

        failThreeTimes("ravi");

        assertThat(row("ravi").getLockedUntil()).isEqualTo(secondRoundStart.plus(Duration.ofMinutes(15)));
        assertThatThrownBy(() -> service.ensureNotLocked("ravi")).isInstanceOf(AccountLockedException.class);
    }

    @Test
    void mistakesExactly15MinutesApartStillAddUp() {
        service.recordFailure("ravi");
        service.recordFailure("ravi");
        clock.advance(Duration.ofMinutes(15));

        assertThat(service.recordFailure("ravi").locked()).isTrue();
    }

    @Test
    void mistakesMoreThan15MinutesOldAreForgotten() {
        service.recordFailure("ravi");
        service.recordFailure("ravi");
        clock.advance(Duration.ofMinutes(15).plusSeconds(1));

        FailedLogin next = service.recordFailure("ravi");

        assertThat(next.attemptsLeft()).isEqualTo(2);
        assertThat(row("ravi").getFailedAttempts()).isEqualTo(1);
    }

    @Test
    void eachMistakeRestartsThe15MinuteWindow() {
        // 10 minutes apart each: never 15 minutes since the previous mistake, so all 3 count.
        service.recordFailure("ravi");
        clock.advance(Duration.ofMinutes(10));
        service.recordFailure("ravi");
        clock.advance(Duration.ofMinutes(10));

        assertThat(service.recordFailure("ravi").locked()).isTrue();
    }

    @Test
    void successDeletesTheRow() {
        service.recordFailure("ravi");
        service.recordSuccess("ravi");

        assertThat(repository.findById("ravi")).isEmpty();
    }

    @Test
    void successForANameWithNoRowIsHarmless() {
        assertThatCode(() -> service.recordSuccess("nobody")).doesNotThrowAnyException();
    }

    @Test
    void spellingsOfTheSameNameShareOneCounter() {
        service.recordFailure("Ravi");
        service.recordFailure("  RAVI  ");
        FailedLogin third = service.recordFailure("ravi");

        assertThat(third.locked()).isTrue();
        assertThat(repository.findAll()).singleElement()
                .extracting(LoginAttempt::getFailedAttempts).isEqualTo(3);
        assertThat(repository.findById("ravi")).isPresent();
        assertThatThrownBy(() -> service.ensureNotLocked("rAvI")).isInstanceOf(AccountLockedException.class);
    }

    @Test
    void differentNamesHaveSeparateCounters() {
        failThreeTimes("ravi");

        assertThat(service.recordFailure("ravi2").attemptsLeft()).isEqualTo(2);
        assertThatCode(() -> service.ensureNotLocked("ravi2")).doesNotThrowAnyException();
    }
}
