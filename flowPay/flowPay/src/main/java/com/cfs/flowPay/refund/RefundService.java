package com.cfs.flowPay.refund;

import com.cfs.flowPay.common.ApiException;
import com.cfs.flowPay.common.Idempotency;
import com.cfs.flowPay.kafka.EventService;
import com.cfs.flowPay.merchant.Merchant;
import com.cfs.flowPay.merchant.MerchantService;
import com.cfs.flowPay.payment.Payment;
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


    public RefundService(RefundRepository repo, MerchantService merchants, PaymentService payments, EventService events, LedgerService ledger) {
        this.repo = repo;
        this.merchants = merchants;
        this.payments = payments;
        this.events = events;
        this.ledger = ledger;
    }

    public Refund create(String m , String key, RefundDtos.Create request){
        Idempotency.validation(key);
        Merchant merchant = merchants.lock(m);
        Refund old = repo.findByMerchantIdAndIdempotencyKey(m,key).orElse(null);
        if(old!=null){
            if(!old.paymentId.equals(request.paymentId()) || old.amount!=request.amount()){
                throw ApiException.conflict(("Idempotency key reused with different refund"));
            }
            return old;
        }

        Payment p= payments.get(m,request.paymentId());
        if(!p.status.equals("SUCCESS"))
            throw ApiException.conflict("Only success payment with different refund")

        if(request.amount()<1 || request.amount()->p.amount-p.refunded)
            throw ApiException.conflict("Refund exceeds remaining payment amount");
    }
}
