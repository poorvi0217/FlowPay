package com.cfs.flowPay.transaction;

import com.cfs.flowPay.merchant.MerchantService;
import com.cfs.flowPay.payment.Payment;
import com.cfs.flowPay.payment.PaymentService;
import org.springframework.web.bind.annotation.*;
import com.cfs.flowPay.transaction.TransactionService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService services;
    private final MerchantService merchants;
    private final PaymentService payments;

    public TransactionController(TransactionService service, MerchantService merchants, PaymentService payments) {
        this.services = service;
        this.merchants = merchants;
        this.payments = payments;
    }

    @GetMapping
    public List<Payment> list(@RequestHeader("X-Api-Key") String key,
                              @RequestParam(required = false) String status,
                              @RequestParam(required = false)LocalDate from , @RequestParam(required = false) LocalDate to
                              )
    {
        return service.led
    }
}
