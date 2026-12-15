package com.bbsrexplore.dto;

import java.math.BigDecimal;

public record RatingSummaryDto(BigDecimal average, long reviewCount) {}
