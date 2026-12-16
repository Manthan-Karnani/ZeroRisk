package com.zerorisk.auth.controller;

import com.zerorisk.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class AuthControllerTest {

    private static final String INVALID = "Invalid username or password.";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository users;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        users.deleteAll();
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
    void newAccountStartsWithOneLakhBalance() throws Exception {
        registerUser("Asha", "secret123");

        MockHttpSession session = (MockHttpSession) login("Asha", "secret123")
                .andExpect(jsonPath("$.balance").value(100000.00))
                .andReturn().getRequest().getSession(false);

        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(100000.00));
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
                .andExpect(jsonPath("$.message").value(INVALID));
    }

    @Test
    void unknownUserGetsSameErrorAsWrongPassword() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(body("Nobody", "secret123")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(INVALID));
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

    @Test
    void manyWrongPasswordsNeverLockTheAccount() throws Exception {
        registerUser("Meera", "secret123");
        for (int i = 0; i < 10; i++) {
            login("Meera", "wrong").andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(INVALID));
        }
        login("Meera", "secret123").andExpect(status().isOk());
    }

    /* ---------- Edge cases ---------- */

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
    void blankPasswordIsRejected() throws Exception {
        registerUser("Dev", "secret123");
        for (int i = 0; i < 5; i++) {
            login("Dev", "").andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Password is required."));
        }
        login("Dev", "secret123").andExpect(status().isOk());
    }

    @Test
    void overlongUsernameGetsTheGenericError() throws Exception {
        String longName = "a".repeat(51);
        login(longName, "wrong").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(INVALID));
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
