package com.zerorisk.auth;

import com.zerorisk.auth.lockout.LoginAttemptRepository;
import com.zerorisk.support.MutableClock;
import com.zerorisk.support.TestClockConfig;
import com.zerorisk.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import(TestClockConfig.class)
class AuthControllerTest {

    private static final String WRONG_2_LEFT =
            "Invalid username or password. 2 attempts left before your account is locked for 15 minutes.";
    private static final String WRONG_1_LEFT =
            "Invalid username or password. 1 attempt left before your account is locked for 15 minutes.";
    private static final String LOCKED_15 =
            "Too many failed sign-in attempts. Please try again in 15 minutes.";

    @Autowired
    private MutableClock clock;

    @Autowired
    private LoginAttemptRepository loginAttempts;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository users;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        users.deleteAll();
        loginAttempts.deleteAll();
        clock.reset();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private String body(String username, String password) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
    }

    private void registerUser(String username, String password) throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(body(username, password)))
                .andExpect(status().isCreated());
    }

    private ResultActions login(String username, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(body(username, password)));
    }

    @Test
    void registerThenLogin() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(body("Manthan", "secret123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Manthan"))
                .andExpect(jsonPath("$.password").doesNotExist());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(body("manthan", "secret123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Manthan"));
    }

    @Test
    void passwordIsStoredAsBcryptHash() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(body("Asha", "secret123")))
                .andExpect(status().isCreated());

        String stored = users.findByUsernameIgnoreCase("Asha").orElseThrow().getPasswordHash();
        assertThat(stored).isNotEqualTo("secret123").startsWith("$2a$12$").hasSize(60);
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(body("Ravi", "secret123")));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(body("Ravi", "wrongpass")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(WRONG_2_LEFT));
    }

    @Test
    void unknownUserGetsSameErrorAsWrongPassword() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(body("Nobody", "secret123")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(WRONG_2_LEFT));
    }

    @Test
    void duplicateUsernameIsRejected() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(body("Priya", "secret123")));

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(body("PRIYA", "another123")))
                .andExpect(status().isConflict());
    }

    @Test
    void shortPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(body("Kiran", "short")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Password must be between 8 and 72 characters."));
    }

    /* ---------- Lock-out after 3 wrong passwords ---------- */

    @Test
    void thirdWrongPasswordLocksTheAccountFor15Minutes() throws Exception {
        registerUser("Meera", "secret123");

        login("Meera", "wrong1").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(WRONG_2_LEFT));
        login("Meera", "wrong2").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(WRONG_1_LEFT));
        login("Meera", "wrong3").andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "900"))
                .andExpect(jsonPath("$.message").value(LOCKED_15));
    }

    @Test
    void correctPasswordIsRefusedWhileLocked() throws Exception {
        registerUser("Arjun", "secret123");
        for (int i = 0; i < 3; i++) login("Arjun", "wrong");

        clock.advance(Duration.ofMinutes(10));
        login("Arjun", "secret123").andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "300"))
                .andExpect(jsonPath("$.message")
                        .value("Too many failed sign-in attempts. Please try again in 5 minutes."));

        // Usernames are matched without case, so a different spelling is locked too.
        login("ARJUN", "secret123").andExpect(status().isTooManyRequests());
    }

    @Test
    void afterTheLockEndsTheSameRuleAppliesAgain() throws Exception {
        registerUser("Neha", "secret123");
        for (int i = 0; i < 3; i++) login("Neha", "wrong");

        clock.advance(Duration.ofMinutes(15));

        // A fresh set of 3 attempts, and 3 more mistakes lock it again.
        login("Neha", "wrong").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(WRONG_2_LEFT));
        login("Neha", "wrong").andExpect(status().isUnauthorized());
        login("Neha", "wrong").andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value(LOCKED_15));

        clock.advance(Duration.ofMinutes(15));
        login("Neha", "secret123").andExpect(status().isOk());
    }

    @Test
    void successfulLoginClearsEarlierMistakes() throws Exception {
        registerUser("Vikram", "secret123");
        login("Vikram", "wrong");
        login("Vikram", "wrong");
        login("Vikram", "secret123").andExpect(status().isOk());

        login("Vikram", "wrong").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(WRONG_2_LEFT));
    }

    @Test
    void oldMistakesAreForgottenAfter15Minutes() throws Exception {
        registerUser("Sana", "secret123");
        login("Sana", "wrong");
        login("Sana", "wrong");

        clock.advance(Duration.ofMinutes(16));
        login("Sana", "wrong").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(WRONG_2_LEFT));
    }

    @Test
    void unknownUsernamesAreLockedToo() throws Exception {
        // Otherwise an attacker could find real usernames by seeing which ones get locked.
        login("Ghost", "wrong").andExpect(jsonPath("$.message").value(WRONG_2_LEFT));
        login("Ghost", "wrong");
        login("Ghost", "wrong").andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value(LOCKED_15));
    }

    @Test
    void lockingOneUserDoesNotAffectAnother() throws Exception {
        registerUser("Rohan", "secret123");
        registerUser("Isha", "secret123");
        for (int i = 0; i < 3; i++) login("Rohan", "wrong");

        login("Isha", "secret123").andExpect(status().isOk());
    }

    /* ---------- Edge cases ---------- */

    @Test
    void lockedResponseHasOnlyTheMessageField() throws Exception {
        registerUser("Tara", "secret123");
        for (int i = 0; i < 2; i++) login("Tara", "wrong");

        login("Tara", "wrong").andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value(LOCKED_15))
                .andExpect(jsonPath("$.lockedUntil").doesNotExist())
                .andExpect(jsonPath("$.attempts").doesNotExist());
    }

    @Test
    void realAndUnknownUsernamesGetIdenticalResponsesAtEveryStep() throws Exception {
        registerUser("RealUser", "secret123");

        for (int i = 0; i < 4; i++) {
            String real = login("RealUser", "wrong").andReturn().getResponse().getContentAsString();
            String fake = login("FakeUser", "wrong").andReturn().getResponse().getContentAsString();
            assertThat(real).as("attempt %d", i + 1).isEqualTo(fake);
        }
    }

    @Test
    void spacesAroundTheUsernameDoNotGiveExtraAttempts() throws Exception {
        registerUser("Meera", "secret123");
        login("Meera", "wrong");
        login("  Meera", "wrong");
        login("Meera  ", "wrong").andExpect(status().isTooManyRequests());
    }

    @Test
    void blankPasswordIsRejectedWithoutCountingAsAMistake() throws Exception {
        registerUser("Dev", "secret123");
        for (int i = 0; i < 5; i++) {
            login("Dev", "").andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Password is required."));
        }
        login("Dev", "secret123").andExpect(status().isOk());
    }

    @Test
    void overlongUsernameGetsTheGenericErrorAndStoresNothing() throws Exception {
        String longName = "a".repeat(51);
        login(longName, "wrong").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid username or password."));
        assertThat(loginAttempts.count()).isZero();
    }

    @Test
    void fiftyCharacterUsernameIsCountedNormally() throws Exception {
        String name = "b".repeat(50);
        login(name, "wrong").andExpect(status().isUnauthorized());
        assertThat(loginAttempts.findById(name)).isPresent();
    }

    @Test
    void successfulLoginLeavesNoRowBehind() throws Exception {
        registerUser("Lina", "secret123");
        login("Lina", "wrong");
        login("Lina", "secret123").andExpect(status().isOk());

        assertThat(loginAttempts.count()).isZero();
    }

    @Test
    void lockDoesNotBlockRegistrationOfOtherNames() throws Exception {
        for (int i = 0; i < 3; i++) login("Someone", "wrong");

        registerUser("SomeoneElse", "secret123");
        login("SomeoneElse", "secret123").andExpect(status().isOk());
    }

    @Test
    void countdownShrinksMinuteByMinute() throws Exception {
        registerUser("Omar", "secret123");
        for (int i = 0; i < 3; i++) login("Omar", "wrong");

        clock.advance(Duration.ofMinutes(1));
        login("Omar", "secret123").andExpect(jsonPath("$.message")
                .value("Too many failed sign-in attempts. Please try again in 14 minutes."));

        clock.advance(Duration.ofMinutes(13).plusSeconds(30));
        login("Omar", "secret123")
                .andExpect(header().string("Retry-After", "30"))
                .andExpect(jsonPath("$.message")
                        .value("Too many failed sign-in attempts. Please try again in 1 minute."));

        clock.advance(Duration.ofSeconds(30));
        login("Omar", "secret123").andExpect(status().isOk());
    }

    @Test
    void lockedLoginDoesNotCheckThePasswordAtAll() throws Exception {
        // Wrong and right passwords get the same answer while locked, so an attacker
        // learns nothing from guessing during the lock.
        registerUser("Zoya", "secret123");
        for (int i = 0; i < 3; i++) login("Zoya", "wrong");

        String withWrong = login("Zoya", "wrong").andReturn().getResponse().getContentAsString();
        String withRight = login("Zoya", "secret123").andReturn().getResponse().getContentAsString();
        assertThat(withWrong).isEqualTo(withRight);
    }

    @Test
    void meIsUnauthorizedWithoutSignIn() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("You are not signed in."));
    }

    @Test
    void signInKeepsUserSignedInUntilLogout() throws Exception {
        registerUser("Kiran", "secret123");

        MockHttpSession session = (MockHttpSession) login("kiran", "secret123")
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
        assertThat(session).isNotNull();

        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Kiran"));

        mvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isNoContent());
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void failedLoginDoesNotSignIn() throws Exception {
        registerUser("Ravi", "secret123");
        assertThat(login("Ravi", "wrong").andReturn().getRequest().getSession(false)).isNull();
    }

    @Test
    void signInReplacesAnEarlierSession() throws Exception {
        // Session fixation: a session that existed before sign-in must not become the signed-in one.
        registerUser("Meera", "secret123");
        MockHttpSession before = new MockHttpSession();

        MockHttpSession after = (MockHttpSession) mvc.perform(post("/api/auth/login")
                        .session(before)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("Meera", "secret123")))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);

        assertThat(before.isInvalid()).isTrue();
        assertThat(after).isNotNull().isNotSameAs(before);
    }
}
