package com.cfs.flowPay.refund;

import com.cfs.flowPay.kafka.EventService;
import com.cfs.flowPay.merchant.MerchantService;
import com.cfs.flowPay.payment.PaymentService;
import com.cfs.flowPay.transaction.LedgerService;
import org.springframework.stereotype.Service;

@Service
public class RefundService {

    private final RefundRepository repo;
    private final MerchantService merchants;
    private final PaymentService payments;
    private final EventService events;
    private final LedgerService ledger;


}
