package com.example.orders;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest
class LayoutTest {
    @Autowired
    MockMvc mvc;

    @ParameterizedTest
    @CsvSource({"/orders, 受注一覧", "/customers, 得意先一覧"})
    void どの画面にも_題名と共通の部分が入る(String url, String title) throws Exception {
        mvc.perform(get(url))
                .andExpect(content().string(containsString("<title>" + title + " - 受注管理</title>")))
                .andExpect(content().string(containsString("お問い合わせ")))
                .andExpect(content().string(containsString("<h1>" + title + "</h1>")));
    }
}
