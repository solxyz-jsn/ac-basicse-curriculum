package com.example.orders;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest
class OrderPageTest {
    @Autowired
    MockMvc mvc;

    @Test
    void 記号を含む名前は_記号のまま表示される形で出る() throws Exception {
        mvc.perform(get("/orders")).andExpect(content().string(containsString("A&amp;B &lt;商会&gt;")));
    }

    @Test
    void ゼロ件なら_表を出さない() throws Exception {
        mvc.perform(get("/orders").param("customer", "存在しない"))
                .andExpect(content().string(containsString("条件に合う受注はありません")))
                .andExpect(content().string(not(containsString("<table"))));
    }
}
