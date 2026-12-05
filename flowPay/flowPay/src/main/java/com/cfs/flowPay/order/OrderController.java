package com.cfs.flowPay.order;

import com.cfs.flowPay.merchant.MerchantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/orders")
public class OrderController {

    private final OrderService service;
    private final MerchantService merchantService;

    public OrderController(OrderService service, MerchantService merchantService) {
        this.service = service;
        this.merchantService = merchantService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentOrder create(@RequestHeader("X-Api-Kwy") String key , @Valid @RequestBody orderDtos.Create r){
        return service.create(merchantService.authenticate(key).id,r);
    }

    @GetMapping
    public List<PaymentOrder> list(@RequestHeader("X-Api-Kwy") String key){
        return service.list(merchantService.authenticate(key).id);
    }

    @GetMapping("/id")
    public PaymentOrder list(@RequestHeader("X-Api-Kwy") String key , @PathVariable String id){
        return service.get(merchantService.authenticate(key).id , id);
    }
}
