-- どのステップで、何件まで進んで、なぜ止まったか
SELECT s.step_name, s.status, s.read_count AS read, s.write_count AS write,
       s.commit_count AS commit, s.rollback_count AS rollback
  FROM batch_step_execution s
 ORDER BY s.step_execution_id;
