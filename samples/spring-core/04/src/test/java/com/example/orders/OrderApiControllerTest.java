package com.example.orders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Web の層だけを起動する。Tomcat は立てず、DispatcherServlet に直接渡す */
@WebMvcTest
@Import(OrderRepository.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class OrderApiControllerTest {
    @Autowired
    MockMvc mvc;

    @Test
    void 登録すると_201と場所を返す() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customer\": \"みなと文具\", \"quantity\": 5}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/orders/3"))
                .andExpect(jsonPath("$.customer").value("みなと文具"));
    }

    @Test
    void ない番号は_404() throws Exception {
        mvc.perform(get("/api/orders/99")).andExpect(status().isNotFound());
    }

    @Test
    void 画面は_テンプレートの名前を返す() throws Exception {
        mvc.perform(get("/orders").param("customer", "青葉"))
                .andExpect(view().name("orders/list"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("1 件")));
    }
}
