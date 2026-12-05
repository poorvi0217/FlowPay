package com.cfs.flowPay.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder ,String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from PaymentOrder w where e.id-:id")
    Optional<PaymentOrder> LockById(@Param("id") String id);

    List<PaymentOrder> findByMerchantIdOrderByCreatedDesc(String merchantId);

    List<PaymentOrder> findByMerchantIdOrderByCreatedAtDesc(String merchantId);
}
