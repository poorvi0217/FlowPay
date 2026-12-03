package com.cfs.flowPay.order;

import com.cfs.flowPay.common.Ids;
import com.cfs.flowPay.merchant.MerchantService;
import com.cfs.flowPay.payment.PaymentRepository;

public class OrderService {

    private final PaymentRepository repo;

    private final MerchantService merchants;

    public OrderService(PaymentRepository repo, MerchantService merchants) {
        this.repo = repo;
        this.merchants = merchants;
    }

    public PaymentOrder create(String merchantId , orderDtos.Create r){
        merchants.lock(merchantId);
        PaymentOrder o = new PaymentOrder();
        o.id = Ids.next("order");
        o.merchantId=merchantId;
        o.amount=r.amount();
        o.receipt=r.receipt();
        return repo.save(o);
    }
}
