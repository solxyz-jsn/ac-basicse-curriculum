package com.example.orders;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doThrow;

@WebMvcTest
class ApiExceptionHandlerTest {
    @Autowired
    MockMvc mvc;

    /** 本物の OrderService の代わりに、好きな例外を投げるものを置く */
    @MockitoBean
    OrderService service;

    @Test
    void 業務の例外は_番号と理由を返す() throws Exception {
        doThrow(new OrderException(HttpStatus.CONFLICT, "E005", "この受注は取り消せません")).when(service).cancel(2, "誤入力");

        mvc.perform(post("/api/orders/2/cancel").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"誤入力\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("E005"));
    }

    @Test
    void 予想外の例外は_中身を見せない() throws Exception {
        doThrow(new IllegalStateException("jdbc:postgresql://10.0.0.12")).when(service).cancel(1, "誤入力");

        mvc.perform(post("/api/orders/1/cancel").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"誤入力\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("jdbc"))));
    }
}
