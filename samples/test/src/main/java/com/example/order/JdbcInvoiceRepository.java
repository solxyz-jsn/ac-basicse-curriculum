package com.example.order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public class JdbcInvoiceRepository implements InvoiceRepository {
    private final DataSource dataSource;

    public JdbcInvoiceRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Invoice> findOverdue(LocalDate today) {
        String sql = """
                SELECT invoice_no, customer_mail, amount, due_date
                  FROM invoice
                 WHERE paid = FALSE
                   AND due_date < ?
                 ORDER BY due_date, invoice_no
                """;
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, today);
            try (ResultSet rs = ps.executeQuery()) {
                List<Invoice> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new Invoice(
                            rs.getString("invoice_no"),
                            rs.getString("customer_mail"),
                            rs.getBigDecimal("amount"),
                            rs.getObject("due_date", LocalDate.class)));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("延滞請求の検索に失敗しました: today=" + today, e);
        }
    }
}
