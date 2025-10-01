package com.nimblix.paymentgeteway.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nimblix.paymentgeteway.model.PaymentOrder;

/**
 * JPA repository for PaymentOrder entity.
 * - Provides CRUD operations
 * - Custom finder for orderId (Razorpay order id)
 */

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {
	PaymentOrder findByOrderId(String orderId);

}
