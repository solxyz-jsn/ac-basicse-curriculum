package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest
@Import(OrderService.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class OrderFormTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    OrderService service;

    @Test
    void 誤りがあれば_入力画面に戻る() throws Exception {
        mvc.perform(post("/orders/confirm").param("customer", "").param("quantity", "1000"))
                .andExpect(view().name("orders/input"))
                .andExpect(model().attributeHasFieldErrors("orderForm", "customer", "quantity"));
    }

    @Test
    void 登録すると_完了画面へ移動させる() throws Exception {
        mvc.perform(post("/orders").param("customer", "青葉商事").param("quantity", "3"))
                .andExpect(redirectedUrl("/orders/complete"));

        assertThat(service.all()).containsExactly("青葉商事 3 個");
    }

    @Test
    void 確認画面の値を書き換えて送っても_登録しない() throws Exception {
        mvc.perform(post("/orders").param("customer", "青葉商事").param("quantity", "-5"))
                .andExpect(view().name("orders/input"));

        assertThat(service.all()).isEmpty();
    }
}
