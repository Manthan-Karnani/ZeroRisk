package com.zerorisk.news.controller;

import com.zerorisk.news.client.MarketauxClient;
import com.zerorisk.news.dto.NewsItem;
import com.zerorisk.news.exception.NewsException;
import com.zerorisk.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class NewsControllerTest {

    @Autowired private WebApplicationContext context;
    @Autowired private UserRepository users;
    @MockitoBean private MarketauxClient marketaux; // a fake one, so tests never call the real Marketaux

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        users.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private MockHttpSession signIn() throws Exception {
        String body = "{\"username\":\"Reader\",\"password\":\"secret123\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body));
        return (MockHttpSession) mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getRequest().getSession(false);
    }

    @Test
    void requiresSignIn() throws Exception {
        mvc.perform(get("/api/news")).andExpect(status().isUnauthorized());

        verify(marketaux, never()).fetchNews();
    }

    @Test
    void returnsTheNewsUsingOneCall() throws Exception {
        when(marketaux.fetchNews()).thenReturn(List.of(new NewsItem("Title", "Desc", "https://example.com/1",
                "https://example.com/1.png", "example.com", "2026-01-01T09:00:00.000000Z")));

        mvc.perform(get("/api/news").session(signIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Title"))
                .andExpect(jsonPath("$[0].imageUrl").value("https://example.com/1.png"));

        verify(marketaux, times(1)).fetchNews();
    }

    @Test
    void showsTheReasonWhenNewsCannotBeFetched() throws Exception {
        when(marketaux.fetchNews()).thenThrow(new NewsException("Limit used up"));

        mvc.perform(get("/api/news").session(signIn()))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("Limit used up"));
    }
}
