package com.adauction.model;

import java.math.BigDecimal;

public interface PublisherSummaryProjection {
    String getPublisherId();
    Long getTotalRequests();
    BigDecimal getFillRate();
    BigDecimal getTotalRevenue();
    BigDecimal getAvgClearingPrice();
    BigDecimal getAvgLatencyMs();
}
