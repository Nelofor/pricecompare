package com.pricecompare.dto;
import java.util.List;
public record ProductDto(Long id,String name,String brand,String model,String category,String imageUrl,List<PriceDto> prices) {}
