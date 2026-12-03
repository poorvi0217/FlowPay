package com.cfs.flowPay.order;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class orderDtos {
    public record Create(
            @Min(100) @Max(1000000) long amount , @NotBlank @Size(max = 100) String receipt
    ){};
}
