package com.adauction.model;

import java.math.BigDecimal;

public interface LatencyProjection {
    BigDecimal getP50();
    BigDecimal getP95();
    BigDecimal getP99();
}
