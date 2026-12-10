package com.cfs.flowPay.settlement;

import com.cfs.flowPay.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "settlement",
        uniqueConstraints = @UniqueConstraint(columnNames= {"merchantId" , "idempotencyKey"})
)
public class Settlement extends BaseEntity {

    @Column(nullable = false, length = 48)
    public String merchantId;

    @Column(nullable = false, length = 100)
    public String idempotencyKey;

    @Column(nullable = false)
    public long amount;

    @Column(nullable = false , length = 20)
    public String status= "SETTLED";
}
