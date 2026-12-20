package com.pricecompare.integration;
import java.math.BigDecimal; import java.util.List;
public interface PriceProvider {
 String platform();
 List<ProviderPrice> search(String query,String pinCode);
 record ProviderPrice(String platform,String productName,BigDecimal price,String currency,boolean available,String productUrl,String dataMode) {}
}
