package com.bbsrexplore.dto;

import java.math.BigDecimal;
import java.util.List;

public record PreferencesResponse(
        BigDecimal budgetMin,
        BigDecimal budgetMax,
        BigDecimal maxDistanceKm,
        boolean requiresAccessibility,
        String mood,
        boolean trackRecommendationInteractions,
        List<Integer> categoryIds) {
}