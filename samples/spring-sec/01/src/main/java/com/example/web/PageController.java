package com.example.web;

import java.security.Principal;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PageController {
    @GetMapping(path = "/", produces = MediaType.TEXT_PLAIN_VALUE)
    String top() {
        return "だれでも見られるお知らせ";
    }

    @GetMapping(path = "/orders", produces = MediaType.TEXT_PLAIN_VALUE)
    String orders(Principal principal) {
        return principal.getName() + " さんの受注の一覧";
    }
}
