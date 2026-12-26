package com.example.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ApiTest {
    @Autowired
    MockMvc mvc;

    @Test
    void 出荷済の受注は取り消せない() throws Exception {
        mvc.perform(post("/orders/2/cancellation"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_SHIPPED"));
    }

    @Test
    void 同じ番号で2回送っても_支払いは1件() throws Exception {
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/payments").header("Idempotency-Key", "k-1")
                            .contentType(MediaType.APPLICATION_JSON).content("{\"orderId\": 1, \"amount\": 500}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1));
        }
        mvc.perform(get("/payments")).andExpect(jsonPath("$", hasSize(1)));
    }
}
