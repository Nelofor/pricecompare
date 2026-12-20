package com.pricecompare.dto;
import java.math.BigDecimal; import java.time.Instant;
public record PriceDto(String platform, BigDecimal price, String currency, boolean available, String pinCode, String productUrl, String dataMode, Instant fetchedAt) {}
