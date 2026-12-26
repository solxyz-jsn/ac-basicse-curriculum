package com.example.sec;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** レッスン 1。ログインした人は、見本として X-User ヘッダーで受け取る(本物では、セッションから取る) */
@RestController
class AccessController {
    private static final Logger log = LoggerFactory.getLogger(AccessController.class);
    private static final Path DIR = Path.of(System.getProperty("java.io.tmpdir"), "sec-sample", "reports");
    private final JdbcClient db;

    AccessController(JdbcClient db) throws IOException {
        this.db = db;
        Files.createDirectories(DIR);
        Files.writeString(DIR.resolve("202612.txt"), "12 月の売上 16,300 円\n");
        Files.writeString(DIR.getParent().resolve("db-password.txt"), "公開していないファイルの中身\n");
    }

    // #region owner
    @GetMapping("/bad/orders/{no}")
    ResponseEntity<?> badOrder(@RequestHeader("X-User") String user, @PathVariable String no) {
        return one(db.sql("SELECT * FROM sec_orders WHERE order_no = ?").param(no));
    }

    @GetMapping("/good/orders/{no}")
    ResponseEntity<?> goodOrder(@RequestHeader("X-User") String user, @PathVariable String no) {
        // 番号だけでなく、持ち主も条件に入れる。ないときと、見せられないときを、同じ 404 にする
        return one(db.sql("SELECT * FROM sec_orders WHERE order_no = ? AND owner = ?").params(no, user));
    }
    // #endregion owner

    private static ResponseEntity<?> one(JdbcClient.StatementSpec sql) {
        return sql.query().listOfRows().stream().findFirst()
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "受注がありません")));
    }

    // #region file
    @GetMapping("/bad/reports")
    String badReport(@RequestParam String name) throws IOException {
        return Files.readString(DIR.resolve(name));
    }

    @GetMapping("/good/reports")
    ResponseEntity<String> goodReport(@RequestParam String name) throws IOException {
        if (!name.matches("[0-9]{6}\\.txt")) {          // 許す形を決める。「../ を消す」では、すり抜けられる
            return ResponseEntity.badRequest().body("ファイル名が正しくありません");
        }
        return ResponseEntity.ok(Files.readString(DIR.resolve(name)));
    }
    // #endregion file

    // #region failopen
    @GetMapping("/bad/approve")
    String badApprove(@RequestParam int amount) {
        boolean allowed = true;
        try {
            allowed = amount <= limitOf();
        } catch (RuntimeException e) {
            log.warn("上限を確かめられない");              // そのまま進む
        }
        return allowed ? "承認しました" : "上限を超えています";
    }

    @GetMapping("/good/approve")
    ResponseEntity<String> goodApprove(@RequestParam int amount) {
        try {
            return ResponseEntity.ok(amount <= limitOf() ? "承認しました" : "上限を超えています");
        } catch (RuntimeException e) {
            String id = UUID.randomUUID().toString().substring(0, 8);
            log.error("[{}] 上限を確かめられないので、承認しない", id, e);
            return ResponseEntity.status(503).body("今は承認できません。問い合わせ番号 " + id);
        }
    }
    // #endregion failopen

    /** 上限を管理する別のシステム。止まっている */
    private int limitOf() {
        throw new IllegalStateException("上限のシステムにつながらない");
    }
}
