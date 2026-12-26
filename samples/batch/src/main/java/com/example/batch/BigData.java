package com.example.batch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.stereotype.Component;

/** 大量データの読み方と書き方。JDBC だけで、違いを見る(Spring Batch のジョブではない) */
@Component
class BigData {
    private static final Logger log = LoggerFactory.getLogger(BigData.class);
    private final DataSource dataSource;

    BigData(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    boolean accepts(String name) {
        return Set.of("read", "write").contains(name);
    }

    int run(String name, JobParameters p) throws SQLException {
        long start = System.nanoTime();
        try (Connection con = dataSource.getConnection()) {
            if (name.equals("read")) {
                read(con, Integer.parseInt(p.getString("fetch")), p.getString("autocommit").equals("true"));
            } else {
                write(con, Integer.parseInt(p.getString("commit")), p.getString("batch").equals("true"));
            }
        } catch (OutOfMemoryError e) {
            log.error("メモリが足りない: {}", e.getMessage());
            return 8;
        }
        if (p.getString("time") != null) log.info("{} ミリ秒", (System.nanoTime() - start) / 1_000_000);
        return 0;
    }

    // #region read
    private void read(Connection con, int fetchSize, boolean autoCommit) throws SQLException {
        con.setAutoCommit(autoCommit);
        try (PreparedStatement ps = con.prepareStatement("SELECT id, memo FROM big")) {
            ps.setFetchSize(fetchSize);          // 0 は「まとめて全部」
            long rows = 0;
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rs.getString("memo");
                    rows++;
                }
            }
            log.info("{} 件を読んだ", rows);
        }
    }
    // #endregion read

    // #region write
    private void write(Connection con, int commitSize, boolean batch) throws SQLException {
        con.setAutoCommit(false);
        int rows = 20_000;
        try (PreparedStatement ps = con.prepareStatement("INSERT INTO copied VALUES (?, ?)")) {
            for (int i = 1; i <= rows; i++) {
                ps.setInt(1, i);
                ps.setString(2, "受注のメモ " + i);
                if (batch) ps.addBatch();        // ためておき、
                else ps.executeUpdate();
                if (i % commitSize == 0 || i == rows) {
                    if (batch) ps.executeBatch();    // まとめて送る
                    con.commit();
                }
            }
        }
        log.info("{} 件を書いた", rows);
    }
    // #endregion write
}
