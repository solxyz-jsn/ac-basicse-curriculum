package com.example.customers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** design.txt(DD-21)の決まりを、外から確かめる。クラスの分け方は決めていない */
@SpringBootTest(properties = "customers.max-credit-limit=2000")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class CustomersTest {
    @Autowired
    MockMvc mvc;

    private ResultActions register(String code, String name, int creditLimit) throws Exception {
        return mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("""
                {"code": "%s", "name": "%s", "creditLimit": %d}""".formatted(code, name, creditLimit)));
    }

    @Test
    void 登録すると_201と場所を返し_1件で取り出せる() throws Exception {
        register("C001", "青葉商事", 1000)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/customers/C001"));

        mvc.perform(get("/api/customers/C001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("青葉商事"))
                .andExpect(jsonPath("$.creditLimit").value(1000));
    }

    @Test
    void 一覧は_コードの順で_名前の一部で絞れる() throws Exception {
        register("C003", "青葉印刷", 0);
        register("C001", "青葉商事", 0);
        register("C002", "若松工業", 0);

        mvc.perform(get("/api/customers"))
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].code").value("C001"))
                .andExpect(jsonPath("$[2].code").value("C003"));
        mvc.perform(get("/api/customers").param("name", "青葉"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void 変更できる() throws Exception {
        register("C001", "青葉商事", 1000);

        mvc.perform(put("/api/customers/C001").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"青葉ホールディングス\", \"creditLimit\": 2000}")).andExpect(status().isOk());

        mvc.perform(get("/api/customers/C001")).andExpect(jsonPath("$.name").value("青葉ホールディングス"));
    }

    @Test
    void 削除すると_見つからなくなる() throws Exception {
        register("C001", "青葉商事", 1000);

        mvc.perform(delete("/api/customers/C001")).andExpect(status().isNoContent());

        mvc.perform(get("/api/customers/C001")).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @CsvSource({"GET", "PUT", "DELETE"})
    void ない得意先は_E101(String method) throws Exception {
        var request = switch (method) {
            case "GET" -> get("/api/customers/C999");
            case "PUT" -> put("/api/customers/C999").contentType(MediaType.APPLICATION_JSON)
                    .content("{\"name\": \"青葉商事\", \"creditLimit\": 0}");
            default -> delete("/api/customers/C999");
        };
        mvc.perform(request)
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("E101"));
    }

    @Test
    void 同じコードは_E102で断り_元のまま残る() throws Exception {
        register("C001", "青葉商事", 1000);

        register("C001", "若松工業", 0).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("E102"));

        mvc.perform(get("/api/customers/C001")).andExpect(jsonPath("$.name").value("青葉商事"));
    }

    @ParameterizedTest
    @CsvSource({
            "X001, 青葉商事, 0, code",
            "C01, 青葉商事, 0, code",
            "C0001, 青葉商事, 0, code",
            "C001, '', 0, name",
            "C001, ' ', 0, name",
            "C001, 123456789012345678901, 0, name",
            "C001, 青葉商事, -1, creditLimit",
    })
    void 入力の誤りは_E100と項目の名前(String code, String name, int creditLimit, String field) throws Exception {
        register(code, name, creditLimit)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("E100"))
                .andExpect(jsonPath("$.errors").value(hasItem(startsWith(field))));
    }

    @Test
    void 変更でも_入力を確かめる() throws Exception {
        register("C001", "青葉商事", 1000);

        mvc.perform(put("/api/customers/C001").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\", \"creditLimit\": 0}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("E100"));
    }

    @Test
    void 与信の上限は_設定の値で決まる() throws Exception {
        register("C001", "青葉商事", 2000).andExpect(status().isCreated());
        register("C002", "若松工業", 2001).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("E103"));
    }

    @Test
    void 画面に_件数と名前が出る() throws Exception {
        mvc.perform(get("/customers")).andExpect(content().string(containsString("得意先はありません")));

        register("C001", "青葉商事", 0);
        mvc.perform(get("/customers"))
                .andExpect(content().string(containsString("1 件")))
                .andExpect(content().string(containsString("青葉商事")));
    }

    @Test
    void 見せるのは_healthだけ() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(get("/actuator/env")).andExpect(status().isNotFound());
    }
}
