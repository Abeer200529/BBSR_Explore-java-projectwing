package com.bbsrexplore.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record PreferencesRequest(

        @DecimalMin(value = "0.0", message = "Minimum budget cannot be negative")
        @Digits(integer = 8, fraction = 2, message = "Invalid minimum budget")
        BigDecimal budgetMin,

        @DecimalMin(value = "0.0", message = "Maximum budget cannot be negative")
        @Digits(integer = 8, fraction = 2, message = "Invalid maximum budget")
        BigDecimal budgetMax,

        @DecimalMin(value = "0.0", inclusive = false, message = "Distance must be greater than 0")
        @DecimalMax(value = "100.0", message = "Distance cannot exceed 100 km")
        @Digits(integer = 3, fraction = 2, message = "Invalid distance")
        BigDecimal maxDistanceKm,

        @NotNull(message = "requiresAccessibility is required")
        Boolean requiresAccessibility,

        @Size(max = 50, message = "Mood must be at most 50 characters")
        String mood,

        @NotNull(message = "trackRecommendationInteractions is required")
        Boolean trackRecommendationInteractions,

        @Size(max = 20, message = "You can select at most 20 categories")
        List<@NotNull(message = "Category id cannot be null") Integer> categoryIds) {
}