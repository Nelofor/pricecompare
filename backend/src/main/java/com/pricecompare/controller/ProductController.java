package com.pricecompare.controller;
import com.pricecompare.dto.*; import com.pricecompare.service.PriceComparisonService; import org.springframework.web.bind.annotation.*; import java.util.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
@RestController @RequestMapping("/api/v1")
public class ProductController {
 private final PriceComparisonService service; public ProductController(PriceComparisonService s){service=s;}
 @PostMapping("/products/extract-link")
 public ProductLinkDetailsDto extractLink(@RequestBody Map<String,String> body){
  String raw=body.getOrDefault("url","");
  URI uri;
  try{uri=URI.create(raw);}catch(Exception e){throw new IllegalArgumentException("Invalid product URL");}
  if(!( "http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) throw new IllegalArgumentException("Only HTTP(S) product URLs are supported");
  String host=uri.getHost()==null?"":uri.getHost().toLowerCase(Locale.ROOT);
  boolean allowed=host.equals("flipkart.com")||host.endsWith(".flipkart.com")||host.equals("amazon.in")||host.endsWith(".amazon.in")||host.equals("blinkit.com")||host.endsWith(".blinkit.com")||host.equals("swiggy.com")||host.endsWith(".swiggy.com")||host.equals("zepto.com")||host.endsWith(".zepto.com")||host.equals("bigbasket.com")||host.endsWith(".bigbasket.com")||host.equals("myntra.com")||host.endsWith(".myntra.com");
  if(!allowed) throw new IllegalArgumentException("Unsupported retailer URL");
  try{
   HttpRequest request=HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(12)).header("User-Agent","Mozilla/5.0").header("Accept","text/html").GET().build();
   HttpResponse<String> response=HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(8)).build().send(request,HttpResponse.BodyHandlers.ofString());
   String html=response.body();
   String title=meta(html,"og:title");
   if(title.isBlank()) title=tagText(html,"title");
   String image=meta(html,"og:image");
   String description=meta(html,"og:description");
   return new ProductLinkDetailsDto(decode(title),decode(image),decode(description),host);
  }catch(Exception e){throw new IllegalArgumentException("Could not read product metadata from this link");}
 }
 private String meta(String html,String property){
  Pattern p=Pattern.compile("<meta[^>]+(?:property|name)=?[\"']"+Pattern.quote(property)+"[\"'][^>]+content=[\"']([^\"']*)[\"'][^>]*>",Pattern.CASE_INSENSITIVE);
  Matcher m=p.matcher(html); if(m.find()) return m.group(1);
  p=Pattern.compile("<meta[^>]+content=[\"']([^\"']*)[\"'][^>]+(?:property|name)=?[\"']"+Pattern.quote(property)+"[\"'][^>]*>",Pattern.CASE_INSENSITIVE);
  m=p.matcher(html); return m.find()?m.group(1):"";
 }
 private String tagText(String html,String tag){
  Matcher m=Pattern.compile("<"+tag+"[^>]*>(.*?)</"+tag+">",Pattern.CASE_INSENSITIVE|Pattern.DOTALL).matcher(html);
  return m.find()?m.group(1).replaceAll("<[^>]+>","").trim(): "";
 }
 private String decode(String value){return value.replace("&amp;","&").replace("&quot;","\"").replace("&#39;","'").replace("&lt;","<").replace("&gt;",">");}
 @GetMapping("/products/search") public List<ProductDto> search(@RequestParam String q,@RequestParam(defaultValue="") String pinCode){return service.search(q,pinCode);}
 @GetMapping("/products/{id}") public ProductDto product(@PathVariable Long id,@RequestParam(defaultValue="") String pinCode){return service.compare(id,pinCode);}
 @GetMapping("/prices/compare") public ProductDto compare(@RequestParam Long productId,@RequestParam(defaultValue="") String pinCode){return service.compare(productId,pinCode);}
 @GetMapping("/prices/history") public List<PriceDto> history(@RequestParam Long productId){return service.history(productId);}
}
