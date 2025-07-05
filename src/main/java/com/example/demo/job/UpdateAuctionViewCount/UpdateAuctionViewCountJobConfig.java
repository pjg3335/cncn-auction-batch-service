package com.example.demo.job.UpdateAuctionViewCount;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.transaction.PlatformTransactionManager;
import com.example.demo.job.UpdateAuctionViewCount.dto.AuctionViewedRow;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class UpdateAuctionViewCountJobConfig {
  private final JobRepository jobRepository;
  private final PlatformTransactionManager transactionManager;
  private final UpdateAuctionViewCountJobReader reader;
  private final UpdateAuctionViewCountJobWriter writer;

  @Bean(name = "viewCountJob")
  public Job viewCountJob() {
    return new JobBuilder("viewCountJob", jobRepository)
        .start(viewCountStep())
        .build();
  }

  private Step viewCountStep() {
    return new StepBuilder("viewCountStep", jobRepository)
        .<AuctionViewedRow, AuctionViewedRow>chunk(1000, transactionManager)
        .reader(reader)
        .writer(writer)
        .build();
  }
}