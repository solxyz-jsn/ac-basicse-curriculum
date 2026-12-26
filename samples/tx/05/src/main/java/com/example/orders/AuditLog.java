package com.example.orders;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 操作の記録 */
@Service
public class AuditLog {
    private final JdbcClient db;

    public AuditLog(JdbcClient db) {
        this.db = db;
    }

    /** 呼んだ側のトランザクションに入る(既定の REQUIRED) */
    @Transactional
    public void join(String message) {
        db.sql("INSERT INTO audit_log VALUES (?)").param(message).update();
    }

    /** 呼んだ側とは別に、自分だけのトランザクションで確定する */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void separate(String message) {
        db.sql("INSERT INTO audit_log VALUES (?)").param(message).update();
    }

    @Transactional
    public void fail() {
        throw new IllegalStateException("記録に失敗");
    }
}
