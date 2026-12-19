package com.adauction.model;

import java.math.BigDecimal;

public interface TopBidderProjection {
    String getBidderId();
    Long getWins();
    BigDecimal getRevenue();
    Long getWinRank();
}
