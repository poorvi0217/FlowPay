package com.cfs.flowPay.refund;

import com.cfs.flowPay.merchant.MerchantService;
import com.cfs.flowPay.payment.Payment;
import com.cfs.flowPay.payment.PaymentDtos;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.sql.Ref;
import java.util.List;

@RestController
@RequestMapping("/api/refunds")
public class RefundController {

    private final RefundService service;
    private final MerchantService merchant;

    public RefundController(RefundService service, MerchantService merchant) {
        this.service = service;
        this.merchant = merchant;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Refund create(@RequestHeader("X-Api-Key") String key,
                      @RequestHeader("Idempotency-Key") String ik,
                      @Valid @RequestBody RefundDtos.Create r
    ){
        return service.create(merchant.authenticate(key).id, ik,r);
    }

    public List<Refund> list(@RequestHeader("X-Api-Key") String key){
        return service.list(merchant.authenticate(key).id);
    }

}
