package com.example.order;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
@DisplayName("JdbcInvoiceRepository:延滞請求の検索(PostgreSQL)")
class JdbcInvoiceRepositoryTest {

    // 本番と同じメジャーバージョンのイメージを指定する。static なのでクラス内の全テストで 1 つを共有
    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    PGSimpleDataSource dataSource = new PGSimpleDataSource();
    JdbcInvoiceRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUser(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        repository = new JdbcInvoiceRepository(dataSource);

        // テストごとに表を作り直し、前のテストのデータを持ち越さない
        execute("""
                DROP TABLE IF EXISTS invoice;
                CREATE TABLE invoice (
                    invoice_no    VARCHAR(20)   PRIMARY KEY,
                    customer_mail VARCHAR(255),
                    amount        NUMERIC(12,0) NOT NULL,
                    due_date      DATE          NOT NULL,
                    paid          BOOLEAN       NOT NULL
                );
                INSERT INTO invoice VALUES
                    ('INV-001', 'a@example.com', 11000, DATE '2025-03-30', FALSE),
                    ('INV-002', 'b@example.com',  5500, DATE '2025-03-31', FALSE),
                    ('INV-003', 'c@example.com',  3300, DATE '2025-03-01', TRUE),
                    ('INV-004', 'd@example.com',  2200, DATE '2025-03-10', FALSE);
                """);
    }

    @Test
    @DisplayName("IT-021-01 期日が今日より前の未入金だけを、期日の古い順に返す")
    void findsOverdueUnpaid() {
        List<Invoice> result = repository.findOverdue(LocalDate.of(2025, 3, 31));

        assertThat(result)
                .extracting(Invoice::invoiceNo)
                .containsExactly("INV-004", "INV-001");   // 期日当日の INV-002 と入金済みの INV-003 は含まない
        assertThat(result.get(0).amount()).isEqualByComparingTo("2200");
    }

    @Test
    @DisplayName("IT-021-02 該当がなければ空のリスト")
    void emptyWhenNothingOverdue() {
        assertThat(repository.findOverdue(LocalDate.of(2025, 3, 1))).isEmpty();
    }

    private void execute(String sql) throws SQLException {
        try (Connection con = dataSource.getConnection(); Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }
}
