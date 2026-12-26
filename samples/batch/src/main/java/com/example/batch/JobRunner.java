package com.example.batch;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.stereotype.Component;

/** 「job=import date=2026-12-08 file=…」の形の引数でジョブを動かし、結果を終了コードにする */
@Component
class JobRunner implements ApplicationRunner, ExitCodeGenerator {
    private static final Logger log = LoggerFactory.getLogger(JobRunner.class);
    private final JobOperator operator;
    private final JobRepository repository;
    private final Map<String, Job> jobs;
    private final BigData bigData;
    private int exitCode;

    JobRunner(JobOperator operator, JobRepository repository, Map<String, Job> jobs, BigData bigData) {
        this.operator = operator;
        this.repository = repository;
        this.jobs = jobs;
        this.bigData = bigData;
    }

    // #region run
    @Override
    public void run(ApplicationArguments args) throws Exception {
        String name = "";
        var params = new JobParametersBuilder();
        for (String arg : args.getNonOptionArgs()) {
            String[] kv = arg.split("=", 2);
            if (kv[0].equals("job")) name = kv[1];
            else params.addString(kv[0], kv[1]);
        }
        if (bigData.accepts(name)) {
            exitCode = bigData.run(name, params.toJobParameters());
            return;
        }
        if (name.equals("recover")) {
            recover(params.toJobParameters().getString("name"));
            return;
        }

        if (!jobs.containsKey(name)) {
            log.error("ジョブがない: {}", name);
            exitCode = 8;
            return;
        }

        try {
            JobExecution e = operator.start(jobs.get(name), params.toJobParameters());
            long skipped = e.getStepExecutions().stream().mapToLong(s -> s.getSkipCount()).sum();
            exitCode = e.getStatus() != BatchStatus.COMPLETED ? 8 : skipped > 0 ? 4 : 0;
            log.info("ジョブの終わり: {}", e.getStatus());
        } catch (JobInstanceAlreadyCompleteException e) {
            log.error("同じ引数のジョブは、もう正常に終わっている");
            exitCode = 8;
        } catch (JobExecutionAlreadyRunningException e) {
            log.error("同じ引数のジョブが、動いていることになっている");
            exitCode = 8;
        }
    }

    @Override
    public int getExitCode() {
        return exitCode;    // 0: 正常  4: 飛ばした行がある  8: 異常
    }
    // #endregion run

    // #region recover
    /** プロセスが落ちて「動いている」のまま残った記録を、失敗に直す。動いていないことを、人が確かめてから使う */
    private void recover(String name) {
        for (JobExecution e : repository.findRunningJobExecutions(name)) {
            operator.recover(e);
            log.info("実行 {} を {} に直した", e.getId(), e.getStatus());
        }
    }
    // #endregion recover
}
