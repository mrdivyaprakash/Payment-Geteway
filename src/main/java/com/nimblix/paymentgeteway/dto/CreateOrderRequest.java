package com.nimblix.paymentgeteway.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for create-order request from frontend.
 * Only the amount is required.
 */
public class CreateOrderRequest {

    @NotNull
    @Min(1)
    private Long amount; // amount in paise

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }
}

