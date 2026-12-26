package com.example.orders;

import java.io.IOException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final JdbcClient db;
    private final AuditLog audit;

    public OrderService(JdbcClient db, AuditLog audit) {
        this.db = db;
        this.audit = audit;
    }

    private void insert(String orderNo) {
        db.sql("INSERT INTO orders VALUES (?)").param(orderNo).update();
    }

    // #region propagation
    /** 記録も、同じトランザクション。失敗すると、どちらも消える */
    @Transactional
    public void auditJoins() {
        audit.join("登録を始めた");
        insert("A001");
        throw new IllegalStateException("在庫が足りない");
    }

    /** 記録だけは、別に確定させる。失敗しても、記録は残る */
    @Transactional
    public void auditSeparate() {
        audit.separate("登録を始めた");
        insert("A001");
        throw new IllegalStateException("在庫が足りない");
    }
    // #endregion propagation

    // #region traps
    /** 落とし穴 1: 検査例外では、取り消されない */
    @Transactional
    public void checkedException() throws IOException {
        insert("A001");
        throw new IOException("ファイルが書けない");
    }

    /** 検査例外でも取り消すと、はっきり書く */
    @Transactional(rollbackFor = Exception.class)
    public void checkedExceptionRollback() throws IOException {
        insert("A001");
        throw new IOException("ファイルが書けない");
    }

    /** 落とし穴 2: 同じクラスの中から呼ぶと、@Transactional は働かない */
    public void selfCall() {
        registerInTransaction();
    }

    @Transactional
    public void registerInTransaction() {
        insert("A001");
        throw new IllegalStateException("在庫が足りない");
    }

    /** 落とし穴 3: 中の失敗を捕まえても、全体はもう確定できない */
    @Transactional
    public void catchInside() {
        insert("A001");
        try {
            audit.fail();
        } catch (IllegalStateException e) {
            // 記録の失敗は無視して、受注だけは登録したい(つもり)
        }
    }
    // #endregion traps
}
