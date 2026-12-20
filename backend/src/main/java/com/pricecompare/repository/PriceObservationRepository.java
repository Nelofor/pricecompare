package com.pricecompare.repository;
import com.pricecompare.entity.PriceObservation; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface PriceObservationRepository extends JpaRepository<PriceObservation,Long> { List<PriceObservation> findTop50ByProductIdOrderByFetchedAtDesc(Long productId); List<PriceObservation> findTop20ByProductIdAndPinCodeOrderByFetchedAtDesc(Long productId,String pinCode); }
