package com.example.demo.job.UpdateAuctionViewCount;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamException;
import org.springframework.batch.item.ItemStreamReader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import com.example.demo.job.UpdateAuctionViewCount.dto.AuctionViewedRow;
import com.example.demo.job.common.BatchContext;
import com.example.demo.job.common.BatchContextKey;

@Component
@StepScope
class UpdateAuctionViewCountJobReader implements ItemStreamReader<AuctionViewedRow> {
  private final JdbcTemplate jdbcTemplate;
  private final BatchContext batchContext;
  private final int chunkSize = 1500;
  private long lastAuctionViewedId = 0L;
  private Iterator<AuctionViewedRow> buffer = Collections.emptyIterator();

  public UpdateAuctionViewCountJobReader(DataSource dataSource, BatchContext batchContext) {
    this.jdbcTemplate = new JdbcTemplate(dataSource);
    this.batchContext = batchContext;
  }

  @Override
  public AuctionViewedRow read() {
    if (!buffer.hasNext()) {
      List<AuctionViewedRow> results = jdbcTemplate.query(
          "SELECT \"auctionViewedId\", \"auctionUuid\", \"viewerUuid\" FROM \"AuctionViewed\" WHERE \"auctionViewedId\" > ? ORDER BY \"auctionViewedId\" ASC LIMIT ?",
          (rs, rowNum) -> AuctionViewedRow.builder()
              .auctionViewedId(rs.getLong("auctionViewedId"))
              .auctionUuid(rs.getString("auctionUuid"))
              .viewerUuid(rs.getString("viewerUuid"))
              .build(),
          lastAuctionViewedId, chunkSize);
      if (results.isEmpty()) {
        return null;
      }
      lastAuctionViewedId = results.get(results.size() - 1).getAuctionViewedId();
      buffer = results.iterator();
    }

    return buffer.hasNext() ? buffer.next() : null;
  }

  @Override
  public void open(ExecutionContext executionContext) throws ItemStreamException {
    if (batchContext.containsKey(BatchContextKey.LAST_AUCTION_VIEWED_ID.name())) {
      lastAuctionViewedId = batchContext.getLong(BatchContextKey.LAST_AUCTION_VIEWED_ID.name());
    }
  }
}