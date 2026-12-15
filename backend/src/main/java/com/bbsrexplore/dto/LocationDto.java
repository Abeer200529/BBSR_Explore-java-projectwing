package com.bbsrexplore.dto;

import java.math.BigDecimal;

public record LocationDto(String address, BigDecimal latitude, BigDecimal longitude, boolean coordinatesAvailable) {}
