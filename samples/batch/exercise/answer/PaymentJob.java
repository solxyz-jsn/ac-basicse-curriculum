package com.example.batch;

import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;

/** 入金の CSV を取り込む */
@Configuration
class PaymentJob {
    private static final Logger log = LoggerFactory.getLogger(PaymentJob.class);

    record Payment(int line, String no, String customer, int amount) {}

    static class UnknownCustomerException extends RuntimeException {
        UnknownCustomerException(String message) { super(message); }
    }

    @Bean("payments")
    Job payments(JobRepository repository, Step loadPayments) {
        return new JobBuilder("payments", repository).start(loadPayments).build();
    }

    @Bean
    Step loadPayments(JobRepository repository, PlatformTransactionManager tx,
                      FlatFileItemReader<Payment> paymentReader,
                      ItemProcessor<Payment, Payment> paymentProcessor,
                      ItemWriter<Payment> paymentWriter) {
        return new StepBuilder("loadPayments", repository)
                .<Payment, Payment>chunk(2)
                .transactionManager(tx)
                .reader(paymentReader)
                .processor(paymentProcessor)
                .writer(paymentWriter)
                .faultTolerant()
                .skip(UnknownCustomerException.class)
                .skipLimit(10)
                .skipListener(new SkipListener<Payment, Payment>() {
                    @Override
                    public void onSkipInProcess(Payment p, Throwable t) {
                        log.warn("飛ばした: {}", t.getMessage());
                    }
                })
                .build();
    }

    @Bean
    @StepScope
    FlatFileItemReader<Payment> paymentReader(@Value("#{jobParameters['file']}") String file) {
        return new FlatFileItemReaderBuilder<Payment>()
                .name("payments")
                .resource(new FileSystemResource(file))
                .linesToSkip(1)
                .lineMapper((text, line) -> {
                    String[] c = text.split(",");
                    return new Payment(line, c[0], c[1], Integer.parseInt(c[2]));
                })
                .build();
    }

    @Bean
    ItemProcessor<Payment, Payment> paymentProcessor(JdbcClient db) {
        return p -> {
            int found = db.sql("SELECT count(*) FROM balances WHERE customer = ?")
                    .param(p.customer()).query(Integer.class).single();
            if (found == 0) {
                throw new UnknownCustomerException(p.line() + " 行目 " + p.no() + " 得意先 " + p.customer() + " がない");
            }
            return p;
        };
    }

    @Bean
    @StepScope
    ItemWriter<Payment> paymentWriter(JdbcClient db, @Value("#{jobParameters['date']}") String date) {
        return chunk -> {
            int inserted = 0;
            for (Payment p : chunk) {
                // 同じ入金番号がもうあれば、何もしない。だから、何回動かしても同じになる
                inserted += db.sql("INSERT INTO payments VALUES (?, ?, ?, ?) ON CONFLICT (payment_no) DO NOTHING")
                        .params(p.no(), LocalDate.parse(date), p.customer(), p.amount()).update();
            }
            log.info("[loadPayments] {} 件のうち {} 件が新しい", chunk.size(), inserted);
        };
    }
}
