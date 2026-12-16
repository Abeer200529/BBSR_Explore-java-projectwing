package com.bbsrexplore.dto;

import java.util.List;
import java.util.Map;

public record PlaceDetailDto(
        Long id,
        String name,
        String description,
        CategoryRefDto category,
        LocationDto location,
        PriceRangeDto priceRange,
        Map<String, Object> openingHours,
        boolean openingHoursAvailable,
        AmenitiesDto amenities,
        ContactDto contact,
        List<ImageDto> images,
        RatingSummaryDto rating) {
}
