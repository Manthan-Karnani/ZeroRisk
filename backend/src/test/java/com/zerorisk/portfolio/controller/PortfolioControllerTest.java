package com.zerorisk.portfolio.controller;

import com.zerorisk.portfolio.entity.Holding;
import com.zerorisk.portfolio.repository.HoldingRepository;
import com.zerorisk.stock.client.YahooClient;
import com.zerorisk.stock.dto.StockPrice;
import com.zerorisk.stock.exception.StockException;
import com.zerorisk.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PortfolioControllerTest {

    @Autowired private WebApplicationContext context;
    @Autowired private UserRepository users;
    @Autowired private HoldingRepository holdings;
    @MockitoBean private YahooClient yahoo; // a fake one, so tests never call the real Yahoo

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        holdings.deleteAll();
        users.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private MockHttpSession signIn(String username) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"secret123\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body));
        return (MockHttpSession) mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getRequest().getSession(false);
    }

    private Long idOf(String username) {
        return users.findByUsernameIgnoreCase(username).orElseThrow().getId();
    }

    @Test
    void requiresSignIn() throws Exception {
        mvc.perform(get("/api/portfolio")).andExpect(status().isUnauthorized());
    }

    @Test
    void isEmptyWhenTheUserOwnsNothing() throws Exception {
        mvc.perform(get("/api/portfolio").session(signIn("Asha")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void showsOnlyTheStocksOfTheSignedInUser() throws Exception {
        MockHttpSession asha = signIn("Asha");
        signIn("Ravi");
        holdings.save(new Holding(idOf("Asha"), "TCS", 5, new BigDecimal("3350.00")));
        holdings.save(new Holding(idOf("Ravi"), "INFY", 8, new BigDecimal("1450.00")));
        when(yahoo.fetchPrice("TCS")).thenReturn(new StockPrice("TCS", "Tata Consultancy Services", new BigDecimal("3200.50")));

        mvc.perform(get("/api/portfolio").session(asha))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].symbol").value("TCS"))
                .andExpect(jsonPath("$[0].name").value("Tata Consultancy Services"))
                .andExpect(jsonPath("$[0].quantity").value(5))
                .andExpect(jsonPath("$[0].buyPrice").value(3350.00))
                .andExpect(jsonPath("$[0].price").value(3200.50));
    }

    @Test
    void showsTheReasonWhenAPriceCannotBeFetched() throws Exception {
        MockHttpSession asha = signIn("Asha");
        holdings.save(new Holding(idOf("Asha"), "TCS", 5, new BigDecimal("3350.00")));
        when(yahoo.fetchPrice("TCS")).thenThrow(new StockException(HttpStatus.BAD_GATEWAY, "No price right now"));

        mvc.perform(get("/api/portfolio").session(asha))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("No price right now"));
    }
}
