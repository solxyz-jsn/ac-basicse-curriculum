package com.example.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 同じ得意先を、古い形と新しい形で返す */
@RestController
public class CustomerController {
    record CustomerV1(String code, String name, String tel) {
    }

    record Contact(String type, String value) {
    }

    record CustomerV2(String code, String name, java.util.List<Contact> contacts) {
    }

    /** 古い形。いつ終わるかを、ヘッダーでも知らせる */
    @GetMapping("/v1/customers/C01")
    ResponseEntity<CustomerV1> v1() {
        return ResponseEntity.ok()
                .header("Sunset", "Thu, 30 Sep 2027 15:00:00 GMT")
                .body(new CustomerV1("C01", "青葉商事", "03-0000-0001"));
    }

    @GetMapping("/v2/customers/C01")
    CustomerV2 v2() {
        return new CustomerV2("C01", "青葉商事", java.util.List.of(new Contact("tel", "03-0000-0001")));
    }
}
