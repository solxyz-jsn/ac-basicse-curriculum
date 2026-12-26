package com.example.order;

import java.time.LocalDate;
import java.util.List;

public interface InvoiceRepository {
    /** 支払期日が today より前で、未入金の請求 */
    List<Invoice> findOverdue(LocalDate today);
}
