 package com.nimblix.paymentgeteway.model;

import java.time.LocalDateTime;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;


/**
 * Entity representing a payment order stored in our DB.
 *
 * Notes:
 *  - orderId: Razorpay order ID, unique
 *  - amount: stored in paise (use Long to avoid overflow and match Razorpay)
 *  - createdAt: automatically set when persisted
 */

@Entity
@Table(name ="payment-orders")
public class PaymentOrder {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	 private Long id;
        @Column(unique = true )
	    private String orderId;      // Razorpay order ID
	    private String receipt;      // custom receipt ID
	    private Long amount;          // amount in paise
	    private String currency;
	    private String status;       // CREATED, PAID, FAILED
	    private String paymentId;    // Razorpay payment ID after success

	    private LocalDateTime createdAt;

	    @PrePersist
	    public void prePersist() {
	        createdAt = LocalDateTime.now();
	    }
	    
	    // Getters and setters

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public String getOrderId() {
			return orderId;
		}

		public void setOrderId(String orderId) {
			this.orderId = orderId;
		}

		public String getReceipt() {
			return receipt;
		}

		public void setReceipt(String receipt) {
			this.receipt = receipt;
		}

		public Long getAmount() {
			return amount;
		}

		public void setAmount(Long amount) {
			this.amount = amount;
		}

		public String getCurrency() {
			return currency;
		}

		public void setCurrency(String currency) {
			this.currency = currency;
		}

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public String getPaymentId() {
			return paymentId;
		}

		public void setPaymentId(String paymentId) {
			this.paymentId = paymentId;
		}

		public LocalDateTime getCreatedAt() {
			return createdAt;
		}

		public void setCreatedAt(LocalDateTime createdAt) {
			this.createdAt = createdAt;
		}

		    
	    
	    
	    
}
