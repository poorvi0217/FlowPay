package com.cfs.flowPay.payment;

import com.cfs.flowPay.merchant.MerchantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;
    private final MerchantService merchant;

    public PaymentController(PaymentService payment, MerchantService merchant) {
        this.service = payment;
        this.merchant = merchant;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payment create(@RequestHeader("X-Api-Key") String key,
                          @RequestHeader("Idempotency-Key") String ik,
                          @Valid @RequestBody PaymentDtos.Create r
                          ){
        return service.create(merchant.authenticate(key).id, ik,r);
    }

    @GetMapping("/{id}")
    public Payment get(@RequestHeader("X-Api-Key") String key , @PathVariable String id){
        return service.get(merchant.authenticate(key).id , id);
    }

    @PostMapping("/{id}/process")
    public Payment process(@RequestHeader("X-Api-Key") String key , @PathVariable String id){
        return service.process(merchant.authenticate(key).id , id);
    }

    @PostMapping("/{id}/check")
    public Payment check(@RequestHeader("X-Api-Key") String key , @PathVariable String id){
        return service.reconcile(merchant.authenticate(key).id , id);
    }
}
