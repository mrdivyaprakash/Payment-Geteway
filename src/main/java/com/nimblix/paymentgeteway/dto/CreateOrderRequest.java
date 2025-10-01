package com.nimblix.paymentgeteway.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for create-order request from frontend.
 * - amount should be in paise (Long) and >= 1
 */

public class CreateOrderRequest {

	@NotNull
	@Min(1)
	private Long amount; // paise


	public Long getAmount() { return amount; }
	public void setAmount(Long amount) { this.amount = amount; }
}
