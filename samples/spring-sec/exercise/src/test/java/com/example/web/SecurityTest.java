package com.example.web;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {
    private static final UserRequestPostProcessor SATO = user("sato").roles("STAFF");
    private static final UserRequestPostProcessor SUZUKI = user("suzuki").roles("MANAGER");

    @Autowired
    MockMvc mvc;
    @Autowired
    UserDetailsService users;

    @Test
    void ログインしていなければ_ログインの画面へ() throws Exception {
        mvc.perform(get("/orders/A001")).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
    }

    @Test
    void お知らせは_だれでも見られる() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void 担当者は_自分の受注を見られる() throws Exception {
        mvc.perform(get("/orders/A001").with(SATO)).andExpect(status().isOk());
    }

    @Test
    void 担当者には_ほかの人の受注は_ないように見える() throws Exception {
        mvc.perform(get("/orders/A002").with(SATO)).andExpect(status().isNotFound());
    }

    @Test
    void 課長は_全部の受注を見られる() throws Exception {
        mvc.perform(get("/orders/A001").with(SUZUKI)).andExpect(status().isOk());
        mvc.perform(get("/orders/A002").with(SUZUKI)).andExpect(status().isOk());
    }

    @Test
    void 承認は_課長だけ() throws Exception {
        mvc.perform(post("/orders/A001/approval").with(csrf()).with(SATO)).andExpect(status().isForbidden());
        mvc.perform(post("/orders/A001/approval").with(csrf()).with(SUZUKI)).andExpect(status().isOk());
    }

    @Test
    void トークンのない承認は_断る() throws Exception {
        mvc.perform(post("/orders/A001/approval").with(SUZUKI)).andExpect(status().isForbidden());
    }

    @Test
    void 設定に書いていないURLは_だれも使えない() throws Exception {
        mvc.perform(get("/reports/sales").with(SUZUKI)).andExpect(status().isForbidden());
    }

    @Test
    void パスワードは_BCryptで保存し_ログインできる() throws Exception {
        assertTrue(users.loadUserByUsername("sato").getPassword().matches("(\\{bcrypt})?\\$2[aby]\\$.*"));
        mvc.perform(formLogin().user("sato").password("sato-pass")).andExpect(authenticated().withUsername("sato"));
    }
}
