package com.medhasree.ledger;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TransactionApiTest {

    @Autowired
    private MockMvc mvc;

    private String body(String account, long cents, String type) {
        return "{\"accountId\":\"" + account + "\",\"amountCents\":" + cents
                + ",\"currency\":\"USD\",\"type\":\"" + type + "\"}";
    }

    @Test
    void createReturns201() throws Exception {
        mvc.perform(post("/api/transactions")
                        .header("Idempotency-Key", "k-create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("acct-1", 500, "CREDIT")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amountCents").value(500));
    }

    @Test
    void sameKeyIsReplayedNotDuplicated() throws Exception {
        String json = body("acct-replay", 1000, "CREDIT");
        mvc.perform(post("/api/transactions").header("Idempotency-Key", "k-replay")
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/transactions").header("Idempotency-Key", "k-replay")
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
        mvc.perform(get("/api/accounts/acct-replay/transactions"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void balanceIsCreditsMinusDebits() throws Exception {
        mvc.perform(post("/api/transactions").header("Idempotency-Key", "k-b1")
                .contentType(MediaType.APPLICATION_JSON).content(body("acct-bal", 1000, "CREDIT")));
        mvc.perform(post("/api/transactions").header("Idempotency-Key", "k-b2")
                .contentType(MediaType.APPLICATION_JSON).content(body("acct-bal", 300, "DEBIT")));
        mvc.perform(get("/api/accounts/acct-bal/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balanceCents").value(700));
    }

    @Test
    void invalidBodyReturns400() throws Exception {
        mvc.perform(post("/api/transactions").header("Idempotency-Key", "k-bad")
                .contentType(MediaType.APPLICATION_JSON).content(body("acct-1", -5, "CREDIT")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingIdempotencyKeyReturns400() throws Exception {
        mvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON).content(body("acct-1", 100, "CREDIT")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownTransactionReturns404() throws Exception {
        mvc.perform(get("/api/transactions/999999"))
                .andExpect(status().isNotFound());
    }
}
