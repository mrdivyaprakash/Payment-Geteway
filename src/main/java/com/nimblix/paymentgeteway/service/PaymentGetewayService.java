package com.nimblix.paymentgeteway.service;

import java.util.List;


import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.nimblix.paymentgeteway.dto.CreateOrderRequest;
import com.nimblix.paymentgeteway.dto.CreateOrderResponse;
import com.nimblix.paymentgeteway.dto.VerifyPaymentRequest;
import com.nimblix.paymentgeteway.model.PaymentOrder;
import com.nimblix.paymentgeteway.repository.PaymentOrderRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayException;


/**
 * Service layer containing business logic for payments.
 * Responsibilities:
 *  - Build order payload for Razorpay
 *  - Call Razorpay API via RazorpayClientService
 *  - Save order info in DB (PaymentOrder entity)
 *  - Verify and update payments
 *  - Process webhook payloads
 */


@Service
public class PaymentGetewayService {

    private final PaymentOrderRepository repository;
    private final RazorpayClientService razorpayClientService;

    public PaymentGetewayService(PaymentOrderRepository repository, RazorpayClientService razorpayClientService) {
        this.repository = repository;
        this.razorpayClientService = razorpayClientService;
    }

    // Create a new order
    public CreateOrderResponse createOrder(CreateOrderRequest request) throws RazorpayException {
        JSONObject options = new JSONObject();
        options.put("amount", request.getAmount()); // amount in paise
        options.put("currency", "INR");
        options.put("receipt", "rcpt_" + System.currentTimeMillis());

        Order order = razorpayClientService.getClient().orders.create(options);

        PaymentOrder entity = new PaymentOrder();
        entity.setOrderId(order.get("id"));
        entity.setAmount(((Number) order.get("amount")).longValue());
        entity.setCurrency(order.get("currency"));
        entity.setReceipt(order.get("receipt"));
        entity.setStatus(order.get("status"));

        repository.save(entity);
        
       

        return new CreateOrderResponse(order.get("id").toString(), ((Number) order.get("amount")).longValue(),
                order.get("currency").toString(), order.get("receipt").toString(), order.get("status"));
    }

    // Verify payment
    public void verifyAndUpdatePayment(VerifyPaymentRequest request) {
        PaymentOrder order = repository.findByOrderId(request.getRazorpay_order_id());
        if (order != null) {
            order.setPaymentId(request.getRazorpay_payment_id());
            order.setStatus(request.getStatus());
            repository.save(order);
        }
    }

    // Fetch all orders
    public List<PaymentOrder> getAllOrders() {
        return repository.findAll();
    }

    // Fetch one order
    public PaymentOrder getOrderByOrderId(String orderId) {
        return repository.findByOrderId(orderId);
    }

    // Delete order
    public void deleteOrder(String orderId) {
        PaymentOrder order = repository.findByOrderId(orderId);
        if (order != null) {
            repository.delete(order);
        }
    }

    // Handle webhook
    public void handleWebhook(String payload) {
        JSONObject json = new JSONObject(payload);
        String event = json.getString("event");

        if ("payment.captured".equals(event)) {
            JSONObject payment = json.getJSONObject("payload")
                                     .getJSONObject("payment")
                                     .getJSONObject("entity");

            String orderId = payment.getString("order_id");
            String paymentId = payment.getString("id");
            String status = payment.getString("status");

            PaymentOrder order = repository.findByOrderId(orderId);
            if (order != null) {
                order.setPaymentId(paymentId);
                order.setStatus(status);
                repository.save(order);
            }
        }
    }
}


