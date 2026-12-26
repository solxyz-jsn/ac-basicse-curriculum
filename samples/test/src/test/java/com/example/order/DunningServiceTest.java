package com.example.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("DunningService:延滞督促")
class DunningServiceTest {

    @Mock InvoiceRepository invoices;
    @Mock Notifier notifier;

    // 日本時間 2025-04-01 01:00(UTC では 3 月 31 日)に実行した想定
    Clock clock = Clock.fixed(Instant.parse("2025-03-31T16:00:00Z"), ZoneId.of("Asia/Tokyo"));
    DunningService service;

    @BeforeEach
    void setUp() {
        service = new DunningService(invoices, notifier, clock);
    }

    @Test
    @DisplayName("UT-021-01 期日を過ぎた請求の顧客に督促を送る")
    void sendsReminder() {
        when(invoices.findOverdue(LocalDate.of(2025, 4, 1))).thenReturn(List.of(
                new Invoice("INV-001", "taro@example.com", new BigDecimal("11000"), LocalDate.of(2025, 3, 31))));

        int sent = service.remindOverdue();

        assertThat(sent).isEqualTo(1);
        verify(notifier).send("taro@example.com", "請求書 INV-001 のお支払い期日(2025-03-31)が過ぎています");
    }

    @Test
    @DisplayName("UT-021-02 メールアドレスが空の請求には送らない")
    void skipsBlankMail() {
        when(invoices.findOverdue(LocalDate.of(2025, 4, 1))).thenReturn(List.of(
                new Invoice("INV-002", " ", new BigDecimal("5500"), LocalDate.of(2025, 3, 20))));

        int sent = service.remindOverdue();

        assertThat(sent).isZero();
        verify(notifier, never()).send(anyString(), anyString());
    }
}
