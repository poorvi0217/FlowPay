package com.cfs.flowPay.payment;

import com.cfs.flowPay.order.PaymentOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.swing.text.html.Option;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<PaymentOrder , String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from PaymentOrder w where e.id=:id")
    Optional<PaymentOrder> lockById(@Param("id") String id);


    Optional<PaymentOrder> findByMerchantIdOrderByCreatedAtDesc(String merchantId);
}
