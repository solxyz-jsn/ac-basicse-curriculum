package com.example.customers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** design.txt(DD-22)の決まりを確かめる */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class CustomerScreenTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    CustomerService service;

    private ResultActions send(String url, String code, String name) throws Exception {
        return mvc.perform(post(url).param("code", code).param("name", name));
    }

    @Test
    void 入力画面が開く() throws Exception {
        mvc.perform(get("/customers/new"))
                .andExpect(view().name("customers/input"))
                .andExpect(content().string(containsString("name=\"code\"")))
                .andExpect(content().string(containsString("name=\"name\"")));
    }

    @Test
    void 正しければ_確認画面に進み_まだ登録しない() throws Exception {
        send("/customers/confirm", "C001", "青葉商事")
                .andExpect(view().name("customers/confirm"))
                .andExpect(content().string(containsString("青葉商事")));

        assertThat(service.all()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
            "X001, 青葉商事, code, コードは C と数字 3 桁で入力してください",
            "'', 青葉商事, code, コードは C と数字 3 桁で入力してください",
            "C001, ' ', name, 名前は 1〜20 文字で入力してください",
            "C001, 123456789012345678901, name, 名前は 1〜20 文字で入力してください",
    })
    void 誤りがあれば_入力画面に戻り_説明を出す(String code, String name, String field, String message) throws Exception {
        send("/customers/confirm", code, name)
                .andExpect(view().name("customers/input"))
                .andExpect(model().attributeHasFieldErrors("customerForm", field))
                .andExpect(content().string(containsString(message)));
    }

    @Test
    void 誤りがあっても_入力した値は残る() throws Exception {
        send("/customers/confirm", "X001", "青葉商事").andExpect(content().string(containsString("value=\"青葉商事\"")));
    }

    @Test
    void 戻るを押すと_入力した値が残る() throws Exception {
        mvc.perform(post("/customers").param("back", "").param("code", "C001").param("name", "青葉商事"))
                .andExpect(view().name("customers/input"))
                .andExpect(content().string(containsString("value=\"青葉商事\"")));

        assertThat(service.all()).isEmpty();
    }

    @Test
    void 登録すると_完了画面へ移動し_コードが出る() throws Exception {
        var flash = send("/customers", "C001", "青葉商事")
                .andExpect(redirectedUrl("/customers/complete"))
                .andReturn().getFlashMap();

        assertThat(service.all()).containsEntry("C001", "青葉商事");
        mvc.perform(get("/customers/complete").flashAttrs(flash))
                .andExpect(view().name("customers/complete"))
                .andExpect(content().string(containsString("C001")));
    }

    @Test
    void 確認画面の値を書き換えて送っても_登録しない() throws Exception {
        send("/customers", "X001", "青葉商事").andExpect(view().name("customers/input"));

        assertThat(service.all()).isEmpty();
    }

    @Test
    void 同じコードは_入力画面に戻して知らせる() throws Exception {
        service.register("C001", "青葉商事");

        send("/customers", "C001", "若松工業")
                .andExpect(view().name("customers/input"))
                .andExpect(content().string(containsString("このコードはすでに使われています")));
        assertThat(service.all()).containsEntry("C001", "青葉商事");
    }

    @Test
    void 記号を含む名前を_そのまま実行しない() throws Exception {
        send("/customers/confirm", "C001", "<b>青葉</b>")
                .andExpect(view().name("customers/confirm"))
                .andExpect(content().string(not(containsString("<b>青葉"))));
    }

    @Test
    void 題名は画面ごとに変わり_共通の帯が出る() throws Exception {
        mvc.perform(get("/customers/new"))
                .andExpect(content().string(containsString("<title>得意先登録</title>")))
                .andExpect(content().string(containsString("得意先管理")));
        send("/customers/confirm", "C001", "青葉商事")
                .andExpect(content().string(containsString("<title>得意先登録(確認)</title>")))
                .andExpect(content().string(containsString("得意先管理")));
    }
}
