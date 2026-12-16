package com.zerorisk.order.controller;

import com.zerorisk.order.entity.OrderType;
import com.zerorisk.order.entity.StockOrder;
import com.zerorisk.order.exception.InsufficientBalanceException;
import com.zerorisk.order.repository.OrderRepository;
import com.zerorisk.order.service.OrderService;
import com.zerorisk.portfolio.entity.Holding;
import com.zerorisk.portfolio.repository.HoldingRepository;
import com.zerorisk.stock.client.YahooClient;
import com.zerorisk.stock.dto.StockPrice;
import com.zerorisk.user.entity.User;
import com.zerorisk.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class OrderControllerTest {

    @Autowired private WebApplicationContext context;
    @Autowired private UserRepository users;
    @Autowired private HoldingRepository holdings;
    @Autowired private OrderService orderService;
    @MockitoSpyBean private OrderRepository orders; // the real one, but a test can make it fail
    @MockitoBean private YahooClient yahoo; // a fake one, so tests never call the real Yahoo

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        orders.deleteAll();
        holdings.deleteAll();
        users.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private MockHttpSession signIn() throws Exception {
        String body = "{\"username\":\"Asha\",\"password\":\"secret123\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body));
        return (MockHttpSession) mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getRequest().getSession(false);
    }

    private void tcsCosts(String price) {
        when(yahoo.fetchPrice("TCS")).thenReturn(new StockPrice("TCS", "Tata Consultancy Services", new BigDecimal(price)));
    }

    private ResultActions buy(MockHttpSession session, String body) throws Exception {
        return mvc.perform(post("/api/orders/buy").session(session).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private User asha() {
        return users.findByUsernameIgnoreCase("Asha").orElseThrow();
    }

    private void assertNothingWasBought() {
        assertThat(asha().getBalance()).isEqualByComparingTo("100000");
        assertThat(holdings.count()).isZero();
        assertThat(orders.count()).isZero();
    }

    @Test
    void requiresSignIn() throws Exception {
        buy(new MockHttpSession(), "{\"symbol\":\"TCS\",\"quantity\":1}").andExpect(status().isUnauthorized());
    }

    @Test
    void takesTheMoneyAndGivesTheShares() throws Exception {
        MockHttpSession session = signIn();
        tcsCosts("3000.00");

        buy(session, "{\"symbol\":\" tcs \",\"quantity\":10}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.symbol").value("TCS"))
                .andExpect(jsonPath("$.quantity").value(10))
                .andExpect(jsonPath("$.pricePerShare").value(3000.00))
                .andExpect(jsonPath("$.cashLeft").value(70000.00));

        assertThat(asha().getBalance()).isEqualByComparingTo("70000");
        Holding holding = holdings.findByUserIdAndSymbol(asha().getId(), "TCS").orElseThrow();
        assertThat(holding.getQuantity()).isEqualTo(10);
        assertThat(holding.getBuyPrice()).isEqualByComparingTo("3000");
        StockOrder order = orders.findAll().getFirst();
        assertThat(order.getUserId()).isEqualTo(asha().getId());
        assertThat(order.getType()).isEqualTo(OrderType.BUY);
        assertThat(order.getSymbol()).isEqualTo("TCS");
        assertThat(order.getQuantity()).isEqualTo(10);
        assertThat(order.getPrice()).isEqualByComparingTo("3000");
    }

    @Test
    void buyingAgainAveragesThePrice() throws Exception {
        MockHttpSession session = signIn();
        tcsCosts("3000.00");
        buy(session, "{\"symbol\":\"TCS\",\"quantity\":10}").andExpect(status().isCreated());
        tcsCosts("3200.00");
        buy(session, "{\"symbol\":\"TCS\",\"quantity\":10}").andExpect(status().isCreated());

        Holding holding = holdings.findByUserIdAndSymbol(asha().getId(), "TCS").orElseThrow();
        assertThat(holding.getQuantity()).isEqualTo(20);
        assertThat(holding.getBuyPrice()).isEqualByComparingTo("3100");
        assertThat(holdings.count()).isEqualTo(1);
        assertThat(orders.count()).isEqualTo(2);
    }

    @Test
    void canSpendTheWholeBalanceButNotMore() throws Exception {
        MockHttpSession session = signIn();
        tcsCosts("50000.00");

        buy(session, "{\"symbol\":\"TCS\",\"quantity\":3}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Insufficient balance."));
        assertNothingWasBought();

        buy(session, "{\"symbol\":\"TCS\",\"quantity\":2}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cashLeft").value(0.00));
    }

    @Test
    void ignoresAPriceSentByTheBrowser() throws Exception {
        MockHttpSession session = signIn();
        tcsCosts("3000.00");

        buy(session, "{\"symbol\":\"TCS\",\"quantity\":1,\"price\":1}");

        // Charged the real price, not 1 rupee.
        assertThat(asha().getBalance()).isEqualByComparingTo("97000");
    }

    @Test
    void refusesABadQuantity() throws Exception {
        MockHttpSession session = signIn();
        tcsCosts("3000.00");

        for (String quantity : List.of("0", "-5", "1.5", "99999999999", "\"abc\"", "null")) {
            buy(session, "{\"symbol\":\"TCS\",\"quantity\":" + quantity + "}").andExpect(status().isBadRequest());
        }
        assertNothingWasBought();
    }

    @Test
    void changesNothingWhenAStepFails() throws Exception {
        signIn();
        doThrow(new IllegalStateException("database problem")).when(orders).save(any());

        // Saving the order is the last step, so the money and shares were already changed and must be undone.
        assertThatThrownBy(() -> orderService.buy(asha().getId(), "TCS", 1, new BigDecimal("3000.00")))
                .hasMessage("database problem");

        assertNothingWasBought();
    }

    @Test
    void twoPurchasesAtTheSameMomentCannotSpendTheSameMoney() throws Exception {
        signIn();
        Long userId = asha().getId();

        // 10 purchases of 60,000 at once, with 1,00,000 in the account: only one may succeed.
        Callable<Boolean> purchase = () -> {
            try {
                orderService.buy(userId, "TCS", 1, new BigDecimal("60000.00"));
                return true;
            } catch (InsufficientBalanceException e) {
                return false;
            }
        };
        int bought = 0;
        try (ExecutorService threads = Executors.newFixedThreadPool(10)) {
            for (var result : threads.invokeAll(Collections.nCopies(10, purchase))) {
                if (result.get()) bought++;
            }
        }

        assertThat(bought).isEqualTo(1);
        assertThat(asha().getBalance()).isEqualByComparingTo("40000");
        assertThat(orders.count()).isEqualTo(1);
    }
}
