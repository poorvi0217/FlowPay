package com.cfs.flowPay.payment;

import com.cfs.flowPay.bank.MockBankService;
import com.cfs.flowPay.common.ApiException;
import com.cfs.flowPay.common.Idempotency;
import com.cfs.flowPay.common.Ids;
import com.cfs.flowPay.kafka.EventService;
import com.cfs.flowPay.merchant.Merchant;
import com.cfs.flowPay.merchant.MerchantService;
import com.cfs.flowPay.order.OrderService;
import com.cfs.flowPay.order.PaymentOrder;
import com.cfs.flowPay.transaction.LedgerService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {
    private final PaymentRepository repo;
    private final MerchantService merchants;
    private final OrderService orders;
    private final MockBankService bank;
    private final EventService event;
    private final LedgerService ledger;

    public PaymentService(PaymentRepository repo, MerchantService merchants, OrderService orders, MockBankService bank, EventService event, LedgerService ledger) {
        this.repo = repo;
        this.merchants = merchants;
        this.orders = orders;
        this.bank = bank;
        this.event = event;
        this.ledger = ledger;
    }

    public static long fee(Long amount){
        return (Math.multiplyExact(amount, 2) + 99)/100;
    }

    @Transactional
    public Payment create(String m , String key , PaymentDtos.Create r){
        Idempotency.validation(key);
        merchants.lock(m);
        Payment existing = repo.findByMerchantIdAndIdempotencyKey(m, key).orElse(null);
        if(existing!=null){
            if(!existing.orderId.equals(r.orderId())
              || !existing.method.equals(r.method().name())
              || !existing.scenario.equals(r.scenario().name())
            ){
                throw ApiException.conflict("Idempotency key reused with different request");
            }
            return existing;
        }

        PaymentOrder o=orders.get(m,r.orderId());
        if(o.status.equals("PAID")
            || repo.existsByOrderIdAndStatusIn(o.id , List.of("CREATED" , "PENDING" , "SUCCESS"))
        ){
            throw ApiException.conflict("Order already paid or has an active payment");
        }

        Payment p= new Payment();
        p.id= Ids.next("pay");
        p.merchantId = m;
        p.orderId= o.id;
        p.amount = o.amount;
        p.idempotencyKey = key;
        p.method= r.method().name();
        p.scenario= r.scenario().name();
        return repo.save(p);
    }

    public Payment get(String m , String id){
        Payment  p= repo.findById(id).orElseThrow(ApiException::missing);
        if(!p.merchantId.equals(m)) throw ApiException.missing();
        return p;
    }

    public Payment process(String m , String id){
        Merchant merchant= merchants.lock(m);
        Payment p = get(m , id);
        if(!p.status.equals("CREATE")) return p;
        MockBankService.Result result= bank.initiate(p.scenario);
        p.resolvedAt = result.resolveAt();
        finish(merchant, p, result.status());
        return p;
    }

    public void finish(Merchant m , Payment p ,String status){
        p.status = status;
        if(status.equals("SUCCESS")){
            p.fee = fee(p.amount);
            orders.get(m.id, p.orderId).status="PAID";

        }else if(status.equals("FAILED")){

        }
    }

    @Transactional
    public Payment reconcile(String m, String id){
        Merchant merchant = merchants.lock(m);
        Payment p =get(m, id);
        if(p.status.equals("PENDING")){
            finish(merchant,p,bank.Check(p.resolvedAt));
        }
        return  p;
    }

    public Optional<Payment> list(String m){
        return repo.findByMerchantIdOrderByCreatedAtDesc(m);
    }
}
