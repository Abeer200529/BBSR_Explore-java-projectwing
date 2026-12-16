package com.bbsrexplore.dto;

import java.math.BigDecimal;

public record PlaceSummaryDto(
        Long id,
        String name,
        Integer categoryId,
        String categoryName,
        String address,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal averageRating,
        String primaryImageUrl) {}
