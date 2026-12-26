package com.example.web;

import java.security.Principal;
import org.springframework.http.MediaType;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 連絡先のメールアドレスを変える画面 */
@RestController
public class MailController {
    private String mail = "sato@example.com";

    /** Thymeleaf の th:action なら、トークンは自動で入る。ここでは、仕組みが見えるように自分で入れる */
    @GetMapping(path = "/mail", produces = MediaType.TEXT_HTML_VALUE)
    String form(CsrfToken csrf) {
        return """
                <!DOCTYPE html>
                <title>連絡先の変更</title>
                <form method="post" action="/mail">
                  <input type="hidden" name="_csrf" value="%s">
                  <input name="mail" value="%s">
                  <button>変える</button>
                </form>
                """.formatted(csrf.getToken(), mail);
    }

    @PostMapping(path = "/mail", produces = MediaType.TEXT_PLAIN_VALUE)
    String change(@RequestParam String mail, Principal user) {
        this.mail = mail;
        return user.getName() + " の連絡先を " + mail + " に変えました";
    }

    /** 悪い例: GET で変える */
    @GetMapping(path = "/mail/change", produces = MediaType.TEXT_PLAIN_VALUE)
    String changeByGet(@RequestParam String mail, Principal user) {
        return change(mail, user);
    }
}
