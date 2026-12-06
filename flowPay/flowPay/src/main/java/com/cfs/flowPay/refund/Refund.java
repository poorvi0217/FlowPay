package com.cfs.flowPay.refund;

import com.cfs.flowPay.common.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "refunds", uniqueConstraints =
    @UniqueConstraint(columnNames = {"merchantId" , "idempotencyKey"})
)
public class Refund extends BaseEntity {

    @Column(nullable = false, length = 48)
    public String merchantId;

    @Column(nullable = false, length = 48)
    public String paymentId;

    @Column(nullable = false, length = 100)
    public String idempotencyId;

    @Column(nullable = false)
    public String amount;

    @Column(nullable = false , length = 20)
    public String status ="SUCCESS";
}
