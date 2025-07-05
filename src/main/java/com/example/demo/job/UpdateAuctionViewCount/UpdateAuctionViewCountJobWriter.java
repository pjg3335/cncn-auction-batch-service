package com.example.demo.job.UpdateAuctionViewCount;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamException;
import org.springframework.batch.item.ItemStreamWriter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import com.example.demo.job.UpdateAuctionViewCount.dto.AuctionViewedRow;
import com.example.demo.job.common.BatchContext;
import com.example.demo.job.common.BatchContextKey;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

@Component
@StepScope
public class UpdateAuctionViewCountJobWriter implements ItemStreamWriter<AuctionViewedRow> {
  private Long lastAuctionViewedId = null;
  private final JdbcTemplate jdbcTemplate;
  private final BatchContext batchContext;

  public UpdateAuctionViewCountJobWriter(DataSource dataSource, BatchContext batchContext) {
    this.jdbcTemplate = new JdbcTemplate(dataSource);
    this.batchContext = batchContext;
  }

  @Override
  public void write(Chunk<? extends AuctionViewedRow> items) throws Exception {
    Map<String, Integer> viewCountMap = new HashMap<>();
    for (AuctionViewedRow item : items) {
      viewCountMap.put(
          item.getAuctionUuid(),
          viewCountMap.getOrDefault(item.getAuctionUuid(), 0) + 1);
    }

    List<Object[]> batchParams = viewCountMap.entrySet().stream()
        .map(entry -> new Object[] {
            entry.getValue(),
            UUID.fromString(entry.getKey())
        })
        .sorted(Comparator.comparing(o -> (String) o[1]))
        .toList();

    lastAuctionViewedId = items.getItems().get(items.size() - 1).getAuctionViewedId();
    jdbcTemplate.batchUpdate(
        "UPDATE \"Auctions\" SET \"viewCount\" = \"viewCount\" + ? WHERE \"auctionUuid\" = ?",
        batchParams);
  }

  @Override
  public void update(ExecutionContext executionContext) throws ItemStreamException {
    if (lastAuctionViewedId != null) {
      batchContext.putLong(BatchContextKey.LAST_AUCTION_VIEWED_ID.name(), lastAuctionViewedId);
    }
  }
}