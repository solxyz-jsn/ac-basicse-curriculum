package com.example.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class OrderMapperTest {
    @Autowired
    OrderMapper mapper;
    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void 表を作り直す() throws Exception {
        Path schema = Files.exists(Path.of("../schema.sql")) ? Path.of("../schema.sql") : Path.of("../../schema.sql");
        jdbc.execute(Files.readString(schema));
    }

    private List<String> search(String name, List<String> statuses, LocalDate from, LocalDate to) {
        return mapper.search(new OrderSearch(name, statuses, from, to)).stream().map(OrderRow::getOrderNo).toList();
    }

    @Test
    void 条件がなければ_新しい順に全部() {
        assertEquals(List.of("A004", "A003", "A002", "A001"), search(null, null, null, null));
        assertEquals(List.of("A004", "A003", "A002", "A001"), search("", List.of(), null, null));
    }

    @Test
    void 得意先の名前の一部で絞る() {
        assertEquals(List.of("A003", "A001"), search("青葉", null, null, null));
    }

    @Test
    void 状態を2つ指定する() {
        assertEquals(List.of("A004", "A002"), search(null, List.of("SHIPPED", "CANCELED"), null, null));
    }

    @Test
    void 終わりの日も含む() {
        assertEquals(List.of("A003", "A002"), search(null, null, LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 3)));
    }

    @Test
    void 名前のパーセントは_ただの文字として扱う() {
        assertEquals(List.of(), search("%", null, null, null));
    }

    @Test
    void 得意先の名前と_明細の件数も読む() {
        OrderRow row = mapper.search(new OrderSearch(null, null, null, null)).getLast();
        assertEquals("青葉商事", row.getCustomerName());
        assertEquals("RECEIVED", row.getStatus());
        assertEquals(2, row.getLineCount());
    }

    @Test
    void 明細のない受注も_0件として出る() {
        jdbc.execute("DELETE FROM order_lines WHERE order_no = 'A004'");
        assertEquals(0, mapper.search(new OrderSearch(null, null, null, null)).getFirst().getLineCount());
    }

    @Test
    void 出荷は_受付中で_版が同じときだけ() {
        assertEquals(1, mapper.ship("A001", 1));
        assertEquals(0, mapper.ship("A001", 1));
        assertEquals(0, mapper.ship("A002", 1));
        assertEquals(0, mapper.ship("A003", 9));
        assertEquals(2, jdbc.queryForObject("SELECT version FROM orders WHERE order_no = 'A001'", Integer.class));
    }
}
