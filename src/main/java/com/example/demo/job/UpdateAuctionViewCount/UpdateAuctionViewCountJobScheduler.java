package com.example.demo.job.UpdateAuctionViewCount;

import java.time.LocalDateTime;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import com.example.demo.job.common.BatchContext;
import com.example.demo.job.common.BatchContextKey;
import org.springframework.scheduling.annotation.Scheduled;

@Component
public class UpdateAuctionViewCountJobScheduler {
  private final JobLauncher jobLauncher;
  private final Job job;
  private final BatchContext batchContext;

  public UpdateAuctionViewCountJobScheduler(
      JobLauncher jobLauncher,
      @Qualifier("viewCountJob") Job job,
      BatchContext batchContext) {
    this.jobLauncher = jobLauncher;
    this.job = job;
    this.batchContext = batchContext;
  }

  @Scheduled(cron = "0 */10 * * * *")
  public void runJob() {
    try {
      System.out.println("[" + job.getName() + "] 시작: " + LocalDateTime.now() + " lastAuctionViewedId: "
          + batchContext.getLong(BatchContextKey.LAST_AUCTION_VIEWED_ID.name()));

      JobParameters params = new JobParametersBuilder()
          .addLong("time", System.currentTimeMillis())
          .toJobParameters();
      jobLauncher.run(job, params);

      System.out.println("[" + job.getName() + "] 종료: " + LocalDateTime.now() + " lastAuctionViewedId: "
          + batchContext.getLong(BatchContextKey.LAST_AUCTION_VIEWED_ID.name()));
    } catch (Exception e) {
      System.out.println("[" + job.getName() + "] 오류: " + e.getMessage());
    }
  }
}
