package com.example.sec;

import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

/** レッスン 2。入力が、SQL や HTML の一部になってしまう形と、ならない形 */
@RestController
class InjectionController {
    private final JdbcClient db;

    InjectionController(JdbcClient db) {
        this.db = db;
    }

    // #region sql
    @GetMapping("/bad/search")
    List<Map<String, Object>> badSearch(@RequestParam String customer) {
        String sql = "SELECT order_no, customer FROM sec_orders"
                + " WHERE owner = 'sato' AND customer = '" + customer + "'";
        return db.sql(sql).query().listOfRows();
    }

    @GetMapping("/good/search")
    List<Map<String, Object>> goodSearch(@RequestParam String customer) {
        return db.sql("SELECT order_no, customer FROM sec_orders WHERE owner = 'sato' AND customer = ?")
                .param(customer).query().listOfRows();
    }
    // #endregion sql

    // #region sort
    private static final Map<String, String> SORT = Map.of("no", "order_no", "amount", "amount DESC");

    @GetMapping("/good/list")
    List<Map<String, Object>> list(@RequestParam(defaultValue = "no") String sort) {
        // 列の名前は ? にできない。決めた表から選ぶ
        String orderBy = SORT.getOrDefault(sort, "order_no");
        return db.sql("SELECT order_no, amount FROM sec_orders ORDER BY " + orderBy).query().listOfRows();
    }
    // #endregion sort

    // #region xss
    @GetMapping(value = "/bad/hello", produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8")
    String badHello(@RequestParam String q) {
        return "<p>「" + q + "」の検索結果</p>";
    }

    @GetMapping(value = "/good/hello", produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8")
    String goodHello(@RequestParam String q) {
        return "<p>「" + HtmlUtils.htmlEscape(q, "UTF-8") + "」の検索結果</p>";    // Thymeleaf の th:text と同じ
    }
    // #endregion xss
}
