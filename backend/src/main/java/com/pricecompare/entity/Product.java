package com.pricecompare.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="products")
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="canonical_name",nullable=false) private String canonicalName;
 private String brand; private String model; private String category;
 @Column(name="created_at",insertable=false,updatable=false) private Instant createdAt;
 protected Product() {}
 public Product(String name,String brand,String model,String category){this.canonicalName=name;this.brand=brand;this.model=model;this.category=category;}
 public Long getId(){return id;} public String getCanonicalName(){return canonicalName;} public String getBrand(){return brand;} public String getModel(){return model;} public String getCategory(){return category;}
 public void setCanonicalName(String canonicalName){this.canonicalName=canonicalName;}
}
