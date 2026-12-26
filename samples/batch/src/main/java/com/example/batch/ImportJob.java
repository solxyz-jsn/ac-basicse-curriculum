package com.example.batch;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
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
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;

/** 受注の CSV を、DB に取り込む */
@Configuration
class ImportJob {
    private static final Logger log = LoggerFactory.getLogger(ImportJob.class);

    record Order(int line, String orderNo, String customer, int amount) {}

    static class BadRowException extends RuntimeException {
        BadRowException(String message) { super(message); }
    }

    // #region job
    @Bean("import")
    Job importOrders(JobRepository repository, Step checkFile, Step loadOrders) {
        return new JobBuilder("import", repository)
                .start(checkFile)      // 1 回だけの処理 = タスクレット
                .next(loadOrders)      // 1 件ずつの処理 = チャンク
                .build();
    }

    @Bean
    Step loadOrders(JobRepository repository, PlatformTransactionManager tx,
                    FlatFileItemReader<Order> reader, ItemProcessor<Order, Order> processor,
                    ItemWriter<Order> writer) {
        return new StepBuilder("loadOrders", repository)
                .<Order, Order>chunk(3)          // 3 件ごとに確定する
                .transactionManager(tx)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }
    // #endregion job

    // #region tasklet
    @Bean
    @StepScope
    org.springframework.batch.core.step.tasklet.Tasklet checkFileTasklet(
            @Value("#{jobParameters['file']}") String file) {
        return (contribution, context) -> {
            long lines;
            try (var s = Files.lines(Path.of(file))) {
                lines = s.count() - 1;           // 見出しの行を除く
            }
            if (lines == 0) throw new IllegalStateException("0 件のファイルが届いた");
            log.info("[checkFile] {} 件", lines);
            return RepeatStatus.FINISHED;
        };
    }
    // #endregion tasklet

    @Bean
    Step checkFile(JobRepository repository, PlatformTransactionManager tx,
                   org.springframework.batch.core.step.tasklet.Tasklet checkFileTasklet) {
        return new StepBuilder("checkFile", repository).tasklet(checkFileTasklet, tx).build();
    }

    // #region parts
    @Bean
    @StepScope
    FlatFileItemReader<Order> reader(@Value("#{jobParameters['file']}") String file) {
        return new FlatFileItemReaderBuilder<Order>()
                .name("orders")                  // どこまで読んだかを、この名前で記録する
                .resource(new FileSystemResource(file))
                .linesToSkip(1)
                .lineMapper((text, line) -> {
                    String[] c = text.split(",");
                    return new Order(line, c[0], c[1], Integer.parseInt(c[2]));
                })
                .build();
    }

    @Bean
    @StepScope
    ItemProcessor<Order, Order> processor(@Value("#{jobParameters['slow'] ?: '0'}") long slow) {
        return order -> {
            Thread.sleep(slow);                  // レッスン 5 で、途中で止めるための待ち時間
            if (order.amount() <= 0) {
                throw new BadRowException(order.line() + " 行目 " + order.orderNo() + " 金額が 0 以下");
            }
            return order;
        };
    }

    @Bean
    @StepScope
    ItemWriter<Order> writer(JdbcClient db, @Value("#{jobParameters['date']}") String date) {
        return chunk -> {
            for (Order o : chunk) {
                db.sql("INSERT INTO orders VALUES (?, ?, ?, ?)")
                        .params(o.orderNo(), LocalDate.parse(date), o.customer(), o.amount()).update();
            }
            log.info("[loadOrders] {} 件を書いた {}", chunk.size(),
                    chunk.getItems().stream().map(Order::orderNo).toList());
        };
    }
    // #endregion parts

    // #region skip
    /** 悪い行を飛ばし、一覧に残して続ける。3 件を超えたら、止まる */
    @Bean("importSkip")
    Job importSkip(JobRepository repository, Step checkFile, Step loadOrdersSkip) {
        return new JobBuilder("importSkip", repository).start(checkFile).next(loadOrdersSkip).build();
    }

    @Bean
    Step loadOrdersSkip(JobRepository repository, PlatformTransactionManager tx,
                        FlatFileItemReader<Order> reader, ItemProcessor<Order, Order> processor,
                        ItemWriter<Order> writer) {
        return new StepBuilder("loadOrdersSkip", repository)
                .<Order, Order>chunk(3)
                .transactionManager(tx)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(BadRowException.class)     // 業務の誤りだけ。DB の障害では飛ばさない
                .skipLimit(3)
                .skipListener(new SkipListener<Order, Order>() {
                    @Override
                    public void onSkipInProcess(Order o, Throwable t) {
                        log.warn("飛ばした: {}", t.getMessage());
                    }
                })
                .build();
    }
    // #endregion skip

    // #region fail
    /** 失敗したら、理由を 1 行で出す */
    @Bean
    static org.springframework.beans.factory.config.BeanPostProcessor failureLog() {
        return new org.springframework.beans.factory.config.BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String name) {
                if (bean instanceof org.springframework.batch.core.step.AbstractStep step) {
                    step.registerStepExecutionListener(new org.springframework.batch.core.listener.StepExecutionListener() {
                        @Override
                        public org.springframework.batch.core.ExitStatus afterStep(
                                org.springframework.batch.core.step.StepExecution e) {
                            List<Throwable> all = e.getFailureExceptions();
                            if (!all.isEmpty()) {
                                Throwable t = all.getFirst();
                                while (t.getCause() != null) t = t.getCause();
                                log.error("[{}] {}", e.getStepName(), t.getMessage());
                            }
                            return e.getExitStatus();
                        }
                    });
                }
                return bean;
            }
        };
    }
    // #endregion fail
}
