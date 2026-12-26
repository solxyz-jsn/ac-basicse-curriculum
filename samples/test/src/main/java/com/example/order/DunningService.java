package com.example.order;

import java.time.Clock;
import java.time.LocalDate;

/** 期日を過ぎた未入金の請求に督促を送る */
public class DunningService {
    private final InvoiceRepository invoices;
    private final Notifier notifier;
    private final Clock clock;

    public DunningService(InvoiceRepository invoices, Notifier notifier, Clock clock) {
        this.invoices = invoices;
        this.notifier = notifier;
        this.clock = clock;
    }

    /** @return 督促を送った件数 */
    public int remindOverdue() {
        LocalDate today = LocalDate.now(clock);
        int sent = 0;
        for (Invoice invoice : invoices.findOverdue(today)) {
            if (invoice.customerMail() == null || invoice.customerMail().isBlank()) {
                continue;  // 連絡先がない請求は督促リストで別途対応する
            }
            notifier.send(invoice.customerMail(),
                    "請求書 " + invoice.invoiceNo() + " のお支払い期日(" + invoice.dueDate() + ")が過ぎています");
            sent++;
        }
        return sent;
    }
}
