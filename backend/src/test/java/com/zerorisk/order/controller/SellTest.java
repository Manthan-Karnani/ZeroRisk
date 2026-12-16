package com.zerorisk.order.controller;

import com.zerorisk.order.entity.OrderType;
import com.zerorisk.order.entity.StockOrder;
import com.zerorisk.order.exception.NotEnoughSharesException;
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

/** Every test starts with Asha owning 10 TCS bought at 3000, and 1,00,000 in cash. One TCS costs 3200 now. */
@SpringBootTest
class SellTest {

    @Autowired private WebApplicationContext context;
    @Autowired private UserRepository users;
    @Autowired private HoldingRepository holdings;
    @Autowired private OrderService orderService;
    @MockitoSpyBean private OrderRepository orders; // the real one, but a test can make it fail
    @MockitoBean private YahooClient yahoo; // a fake one, so tests never call the real Yahoo

    private MockMvc mvc;
    private MockHttpSession asha;
    private Long ashaId;

    @BeforeEach
    void setUp() throws Exception {
        orders.deleteAll();
        holdings.deleteAll();
        users.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();

        asha = signIn("Asha");
        ashaId = users.findByUsernameIgnoreCase("Asha").orElseThrow().getId();
        holdings.save(new Holding(ashaId, "TCS", 10, new BigDecimal("3000.00")));
        when(yahoo.fetchPrice("TCS")).thenReturn(new StockPrice("TCS", "Tata Consultancy Services", new BigDecimal("3200.00")));
    }

    private MockHttpSession signIn(String username) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"secret123\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body));
        return (MockHttpSession) mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getRequest().getSession(false);
    }

    private ResultActions sell(MockHttpSession session, String quantity) throws Exception {
        String body = "{\"symbol\":\"TCS\",\"quantity\":" + quantity + "}";
        return mvc.perform(post("/api/orders/sell").session(session).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private BigDecimal ashasBalance() {
        User user = users.findById(ashaId).orElseThrow();
        return user.getBalance();
    }

    private void assertNothingWasSold() {
        assertThat(ashasBalance()).isEqualByComparingTo("100000");
        assertThat(holdings.findByUserIdAndSymbol(ashaId, "TCS").orElseThrow().getQuantity()).isEqualTo(10);
        assertThat(orders.count()).isZero();
    }

    @Test
    void requiresSignIn() throws Exception {
        sell(new MockHttpSession(), "1").andExpect(status().isUnauthorized());
        assertNothingWasSold();
    }

    @Test
    void takesTheSharesAndGivesTheMoney() throws Exception {
        sell(asha, "4")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.symbol").value("TCS"))
                .andExpect(jsonPath("$.quantity").value(4))
                .andExpect(jsonPath("$.pricePerShare").value(3200.00))
                .andExpect(jsonPath("$.cashLeft").value(112800.00));

        assertThat(ashasBalance()).isEqualByComparingTo("112800");
        Holding holding = holdings.findByUserIdAndSymbol(ashaId, "TCS").orElseThrow();
        assertThat(holding.getQuantity()).isEqualTo(6);
        assertThat(holding.getBuyPrice()).isEqualByComparingTo("3000"); // selling does not change it
        StockOrder order = orders.findAll().getFirst();
        assertThat(order.getType()).isEqualTo(OrderType.SELL);
        assertThat(order.getUserId()).isEqualTo(ashaId);
        assertThat(order.getQuantity()).isEqualTo(4);
        assertThat(order.getPrice()).isEqualByComparingTo("3200");
    }

    @Test
    void sellingEverythingRemovesTheStock() throws Exception {
        sell(asha, "10").andExpect(status().isCreated());

        assertThat(ashasBalance()).isEqualByComparingTo("132000");
        assertThat(holdings.count()).isZero();
    }

    @Test
    void cannotSellMoreThanOwned() throws Exception {
        sell(asha, "11")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Not enough shares."));
        assertNothingWasSold();
    }

    @Test
    void cannotSellSharesOfAnotherUser() throws Exception {
        sell(signIn("Ravi"), "1").andExpect(status().isConflict());
        assertNothingWasSold();
    }

    @Test
    void refusesABadQuantity() throws Exception {
        for (String quantity : List.of("0", "-5", "1.5", "null")) {
            sell(asha, quantity).andExpect(status().isBadRequest());
        }
        assertNothingWasSold();
    }

    @Test
    void changesNothingWhenAStepFails() {
        doThrow(new IllegalStateException("database problem")).when(orders).save(any());

        // Saving the order is the last step, so the shares and money were already changed and must be undone.
        assertThatThrownBy(() -> orderService.sell(ashaId, "TCS", 10, new BigDecimal("3200.00")))
                .hasMessage("database problem");

        assertNothingWasSold();
    }

    @Test
    void twoSalesAtTheSameMomentCannotSellTheSameShares() throws Exception {
        // 10 sales of 6 shares at once, with 10 shares owned: only one may succeed.
        Callable<Boolean> sale = () -> {
            try {
                orderService.sell(ashaId, "TCS", 6, new BigDecimal("3200.00"));
                return true;
            } catch (NotEnoughSharesException e) {
                return false;
            }
        };
        int sold = 0;
        try (ExecutorService threads = Executors.newFixedThreadPool(10)) {
            for (var result : threads.invokeAll(Collections.nCopies(10, sale))) {
                if (result.get()) sold++;
            }
        }

        assertThat(sold).isEqualTo(1);
        assertThat(ashasBalance()).isEqualByComparingTo("119200");
        assertThat(holdings.findByUserIdAndSymbol(ashaId, "TCS").orElseThrow().getQuantity()).isEqualTo(4);
    }
}
