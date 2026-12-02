package com.cfs.flowPay.bank;

import com.cfs.flowPay.payment.PaymentRepository;
import com.cfs.flowPay.payment.PaymentService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name="app.jobs-enabled", havingValue = "true")
public class BankJobs {

    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService ;

    public BankJobs(PaymentRepository paymentRepository, PaymentService paymentService) {
        this.paymentRepository = paymentRepository;
        this.paymentService = paymentService;
    }

    @Scheduled(fixedDelay = 2000)
    public void completeDelay(){

    }
}
