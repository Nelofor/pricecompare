package com.pricecompare.repository;
import com.pricecompare.entity.Product; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ProductRepository extends JpaRepository<Product,Long> {
 List<Product> findTop20ByCanonicalNameContainingIgnoreCaseOrderByCanonicalNameAsc(String q);
 Optional<Product> findFirstByCanonicalNameIgnoreCase(String q);
}
