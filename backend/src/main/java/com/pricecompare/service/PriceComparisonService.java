package com.pricecompare.service;
import com.pricecompare.dto.*; import com.pricecompare.entity.*; import com.pricecompare.integration.*; import com.pricecompare.repository.*;
import org.springframework.stereotype.Service; import org.springframework.beans.factory.annotation.Value;
import java.util.*; import java.util.stream.Collectors;
@Service
public class PriceComparisonService {
 private final ProductRepository products; private final PriceObservationRepository observations; private final DemoPriceProvider demo;
 @Value("${app.demo-mode:true}") private boolean demoMode;
 public PriceComparisonService(ProductRepository p,PriceObservationRepository o,DemoPriceProvider d){products=p;observations=o;demo=d;}
 public List<ProductDto> search(String q,String pin){
  String query=q==null?"":q.trim(); if(query.length()<2) return List.of();
  List<Product> found=products.findFirstByCanonicalNameIgnoreCase(query).map(p->{p.setCanonicalName(query);return products.save(p);}).map(List::of).orElseGet(List::of);
  if(found.isEmpty()) { Product p=products.save(new Product(query,"","","General")); found=List.of(p); }
  return found.stream().map(p->{ if(demoMode) saveMissingDemo(p,query,pin); return toDto(p,pin); }).collect(Collectors.toList());
 }
 public ProductDto compare(Long id,String pin){ Product p=products.findById(id).orElseThrow(()->new NoSuchElementException("Product not found")); if(demoMode) saveMissingDemo(p,p.getCanonicalName(),pin); return toDto(p,pin); }
 public List<PriceDto> history(Long id){return observations.findTop50ByProductIdOrderByFetchedAtDesc(id).stream().map(this::dto).toList();}
 private void saveMissingDemo(Product p,String q,String pin){
  Set<String> existing=observations.findTop20ByProductIdAndPinCodeOrderByFetchedAtDesc(p.getId(),pin).stream().map(PriceObservation::getPlatform).collect(Collectors.toSet());
  for(var x:demo.search(q,pin)) if(!existing.contains(x.platform())) observations.save(new PriceObservation(p,x.platform(),x.price(),x.currency(),x.available(),pin,x.productUrl(),x.dataMode()));
 }
 private ProductDto toDto(Product p,String pin){var prices=observations.findTop20ByProductIdAndPinCodeOrderByFetchedAtDesc(p.getId(),pin).stream().collect(Collectors.toMap(PriceObservation::getPlatform,x->x,(a,b)->a,LinkedHashMap::new)).values().stream().map(o->dto(o,p.getCanonicalName())).sorted(Comparator.comparing(PriceDto::price)).toList();return new ProductDto(p.getId(),p.getCanonicalName(),p.getBrand(),p.getModel(),p.getCategory(),illustrativeImage(p.getCanonicalName()),prices);}
 private PriceDto dto(PriceObservation o){return dto(o,"");}
 private PriceDto dto(PriceObservation o,String query){
  String url="DEMO".equals(o.getDataMode()) ? demo.searchUrl(o.getPlatform(),query) : o.getProductUrl();
  return new PriceDto(o.getPlatform(),o.getPrice(),o.getCurrency(),o.isAvailable(),o.getPinCode(),url,o.getDataMode(),o.getFetchedAt());
 }
 private String illustrativeImage(String name){
  String n=name.toLowerCase();
  if(n.contains("iphone")||n.contains("phone")) return "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?auto=format&fit=crop&w=800&q=80";
  if(n.contains("earbud")||n.contains("headphone")) return "https://images.unsplash.com/photo-1606220945770-b5b6c2c55bf1?auto=format&fit=crop&w=800&q=80";
  if(n.contains("milk")) return "https://images.unsplash.com/photo-1563636619-e9143da7973b?auto=format&fit=crop&w=800&q=80";
  if(n.contains("rice")) return "https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=800&q=80";
  return "";
 }
}
