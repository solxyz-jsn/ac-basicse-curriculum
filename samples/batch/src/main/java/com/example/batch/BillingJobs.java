package com.example.batch;

import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;

/** 1 日分の受注を集計する。2 回動かすと壊れる形と、何回動かしても同じになる形 */
@Configuration
class BillingJobs {
    private static final Logger log = LoggerFactory.getLogger(BillingJobs.class);

    // #region add
    /** 今の残高に、その日の分を足す */
    @Bean("addBalance")
    Job addBalance(JobRepository repository, PlatformTransactionManager tx, JdbcClient db) {
        return new JobBuilder("addBalance", repository).start(new StepBuilder("add", repository)
                .tasklet((contribution, context) -> {
                    var date = LocalDate.parse((String) context.getStepContext().getJobParameters().get("date"));
                    db.sql("""
                            UPDATE balances b SET amount = b.amount + o.total
                              FROM (SELECT customer, sum(amount) AS total FROM orders
                                     WHERE order_date = ? GROUP BY customer) o
                             WHERE b.customer = o.customer""").param(date).update();
                    return RepeatStatus.FINISHED;
                }, tx).build()).build();
    }
    // #endregion add

    // #region replace
    /** その日の分を消してから、作り直す */
    @Bean("replaceDaily")
    Job replaceDaily(JobRepository repository, PlatformTransactionManager tx, JdbcClient db) {
        return new JobBuilder("replaceDaily", repository).start(new StepBuilder("replace", repository)
                .tasklet((contribution, context) -> {
                    var date = LocalDate.parse((String) context.getStepContext().getJobParameters().get("date"));
                    int deleted = db.sql("DELETE FROM daily_sales WHERE order_date = ?").param(date).update();
                    int inserted = db.sql("""
                            INSERT INTO daily_sales
                            SELECT order_date, customer, sum(amount) FROM orders
                             WHERE order_date = ? GROUP BY order_date, customer""").param(date).update();
                    log.info("[replace] 消した {} 行、作った {} 行", deleted, inserted);
                    return RepeatStatus.FINISHED;
                }, tx).build()).build();
    }
    // #endregion replace
}
