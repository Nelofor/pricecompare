package com.pricecompare.entity;
import jakarta.persistence.*;
import java.math.BigDecimal; import java.time.Instant;
@Entity @Table(name="price_observations")
public class PriceObservation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="product_id",nullable=false) private Product product;
 private String platform; private BigDecimal price; private String currency; private boolean available;
 @Column(name="pin_code") private String pinCode;
 @Column(name="product_url") private String productUrl;
 @Column(name="data_mode") private String dataMode;
 @Column(name="fetched_at",insertable=false,updatable=false) private Instant fetchedAt;
 protected PriceObservation() {}
 public PriceObservation(Product p,String platform,BigDecimal price,String currency,boolean available,String pin,String url,String mode){this.product=p;this.platform=platform;this.price=price;this.currency=currency;this.available=available;this.pinCode=pin;this.productUrl=url;this.dataMode=mode;}
 public Long getId(){return id;} public String getPlatform(){return platform;} public BigDecimal getPrice(){return price;} public String getCurrency(){return currency;} public boolean isAvailable(){return available;} public String getPinCode(){return pinCode;} public String getProductUrl(){return productUrl;} public String getDataMode(){return dataMode;} public Instant getFetchedAt(){return fetchedAt;}
}
