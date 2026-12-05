package com.cfs.flowPay.payment;

import com.cfs.flowPay.order.PaymentOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.swing.text.html.Option;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment , String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Payment w where e.id=:id")
    Optional<PaymentOrder> lockById(@Param("id") String id);


    Optional<Payment> findByMerchantIdAndIdempotencyKey(String m , String k);

    Optional<Payment> findByMerchantIdOrderByCreatedAtDesc(String m);

    boolean existsByOrderIdAndStatusIn(String id, Collection<String> Statuses);

    List<Payment> findTop50ByStatusAndScenarioAndResolvedBeforeOrderByCreatedAtAsc(
      String status , String scenario , Instant now
    );


}
