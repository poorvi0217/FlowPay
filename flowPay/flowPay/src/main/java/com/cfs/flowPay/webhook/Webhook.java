package com.cfs.flowPay.webhook;
import com.cfs.flowPay.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "webhook")
public class Webhook extends BaseEntity {

    @Column(nullable = false, length = 48, unique = true)
    public String eventId;

    @Column(nullable = false, length = 48)
    public String merchantId;

    @Column(length = 48)
    public String url;

    @Column(nullable = false, length = 20)
    public String status ="PENDING";

    @Column(nullable = false)
    public int attempts;

    @Column(length = 500)
    public String lastError;

    Instant nextAttemptAt = Instant.now();
}
