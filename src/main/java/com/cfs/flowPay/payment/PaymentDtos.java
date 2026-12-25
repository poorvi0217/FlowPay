package com.cfs.flowPay.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PaymentDtos {
    public enum Method{
        UPI,
        CARD,
        WALLET,
        NETBANKING
    }

    public enum Scenario{
        SUCCESS,
        FAILURE,
        TIMEOUT,
        DELAYED_SUCCESS
    }

    public record Create(@NotBlank String orderId , @NotNull Method method, @NotBlank Scenario scenario){

    }
}
