package com.pricecompare.integration;
import org.springframework.stereotype.Component; import java.math.BigDecimal; import java.util.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
@Component
public class DemoPriceProvider implements PriceProvider {
 private static final List<String> PLATFORMS=List.of("Flipkart","Amazon","Blinkit","Swiggy Instamart","Zepto","BigBasket","Myntra");
 public String platform(){return "DEMO";}
 public List<ProviderPrice> search(String q,String pin){
  String s=q.toLowerCase(); boolean grocery=s.contains("milk")||s.contains("rice")||s.contains("bread")||s.contains("oil");
  double base=s.contains("iphone")?62999:s.contains("earbud")?2499:s.contains("milk")?68:s.contains("rice")?299:999;
  List<ProviderPrice> out=new ArrayList<>(); int i=0;
  for(String p:PLATFORMS){
   double price=base+(i*137)+(Math.abs(q.hashCode()%53));
   out.add(new ProviderPrice(p,q,BigDecimal.valueOf(price).setScale(2),"INR",true,searchUrl(p,q), "DEMO")); i++; }
  return out;
 }
 public String searchUrl(String platform,String query){
  String encoded=URLEncoder.encode(query, StandardCharsets.UTF_8).replace("+","%20");
  return switch(platform){
   case "Flipkart" -> "https://www.flipkart.com/search?q="+encoded;
   case "Amazon" -> "https://www.amazon.in/s?k="+encoded;
   case "Blinkit" -> "https://blinkit.com/s/?q="+encoded;
   case "Swiggy Instamart" -> "https://www.swiggy.com/search?query="+encoded;
   case "Zepto" -> "https://www.zepto.com/search?query="+encoded;
   case "BigBasket" -> "https://www.bigbasket.com/ps/?q="+encoded;
   case "Myntra" -> "https://www.myntra.com/search?q="+encoded;
   default -> "";
  };
 }
}
