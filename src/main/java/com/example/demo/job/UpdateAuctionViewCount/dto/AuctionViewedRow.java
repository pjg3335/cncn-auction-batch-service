package com.example.demo.job.UpdateAuctionViewCount.dto;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class AuctionViewedRow {
  private Long auctionViewedId;
  private String auctionUuid;
  private String viewerUuid;
}
