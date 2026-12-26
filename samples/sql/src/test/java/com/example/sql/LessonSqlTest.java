package com.example.sql;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

/**
 * lessons/ の各 SQL を、受講者と同じ手順(psql -f)で実行し、出力が同じ名前の .out と一致するかを確かめる。
 * DML の SQL は ROLLBACK で終わるので、実行順に関係なく同じ結果になる。
 */
@Testcontainers
class LessonSqlTest {

    static final Path LESSONS = Path.of("lessons");

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine")
            .withDatabaseName("shop")
            .withUsername("app")
            .withPassword("app")
            .withCopyFileToContainer(MountableFile.forHostPath("db"), "/docker-entrypoint-initdb.d/")
            .withCopyFileToContainer(MountableFile.forHostPath("lessons"), "/lessons/");

    @TestFactory
    Stream<DynamicTest> eachLessonSql() throws IOException {
        return Files.walk(LESSONS)
                .filter(p -> p.toString().endsWith(".sql"))
                .sorted()
                .map(sql -> DynamicTest.dynamicTest(LESSONS.relativize(sql).toString(), () -> {
                    String inContainer = "/lessons/" + LESSONS.relativize(sql).toString().replace('\\', '/');
                    ExecResult r = postgres.execInContainer("psql", "-X", "-U", "app", "-d", "shop", "-f", inContainer);
                    Path out = Path.of(sql.toString().replaceAll("\\.sql$", ".out"));
                    assertThat(r.getStdout() + r.getStderr())
                            .isEqualTo(Files.readString(out, StandardCharsets.UTF_8));
                }));
    }
}
