package com.zerorisk.news;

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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import(TestClockConfig.class)
class NewsControllerTest {

    @Autowired private WebApplicationContext context;
    @Autowired private NewsArticleRepository articles;
    @Autowired private UserRepository users;
    @Autowired private LoginAttemptRepository loginAttempts;
    @Autowired private MutableClock clock;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        articles.deleteAll();
        users.deleteAll();
        loginAttempts.deleteAll();
        clock.reset();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private MockHttpSession signIn() throws Exception {
        String body = "{\"username\":\"Reader\",\"password\":\"secret123\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body));
        return (MockHttpSession) mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getRequest().getSession(false);
    }

    private void store(String uuid, LocalDate day, String publishedAt) {
        NewsProvider.Article a = new NewsProvider.Article(uuid, "Title " + uuid, "Desc", "https://example.com/" + uuid,
                null, "example.com", Instant.parse(publishedAt), List.of("PNB.NS", "PNB.BO"));
        articles.save(new NewsArticle(a, "in", day, clock.instant()));
    }

    @Test
    void requiresSignIn() throws Exception {
        mvc.perform(get("/api/news")).andExpect(status().isUnauthorized());
    }

    @Test
    void returnsOnlyTodaysNewsNewestFirst() throws Exception {
        LocalDate today = NewsFetcher.istDate(clock.instant());
        store("old", today.minusDays(1), "2026-01-01T08:00:00Z");
        store("early", today, "2026-01-01T08:00:00Z");
        store("late", today, "2026-01-01T09:00:00Z");

        mvc.perform(get("/api/news").session(signIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value(today.toString()))
                .andExpect(jsonPath("$.articles.length()").value(2))
                .andExpect(jsonPath("$.articles[0].title").value("Title late"))
                .andExpect(jsonPath("$.articles[0].symbols[1]").value("PNB.BO"))
                .andExpect(jsonPath("$.articles[1].title").value("Title early"));
    }
}
