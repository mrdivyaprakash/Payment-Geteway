package com.nimblix.paymentgeteway.dto;

/**
 * DTO returned to frontend after creating a Razorpay order.
 * Fields:
 *  - orderId: razorpay order id (String)
 *  - amount: amount in paise (Long)
 *  - currency: usually "INR"
 *  - receipt: our receipt id
 *  - key: public Razorpay key (only if you want to expose it to frontend)
 */

public class CreateOrderResponse {

    private String orderId;
    private Long amount;
    private String currency;
    private String receipt;
    private String key;    // public key for frontend
    private String status; // CREATED / PAID / SIGNATURE_INVALID

    public CreateOrderResponse(String orderId, Long amount, String currency, String receipt, String key, String status) {
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.receipt = receipt;
        this.key = key;
        this.status = status;
    }

    // Getters & Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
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

    public String getReceipt() {
        return receipt;
    }

    public void setReceipt(String receipt) {
        this.receipt = receipt;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
