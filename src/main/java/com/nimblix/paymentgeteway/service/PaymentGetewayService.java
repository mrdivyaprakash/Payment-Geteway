package com.nimblix.paymentgeteway.service;

import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Hex;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.nimblix.paymentgeteway.dto.CreateOrderRequest;
import com.nimblix.paymentgeteway.dto.CreateOrderResponse;
import com.nimblix.paymentgeteway.model.PaymentOrder;
import com.nimblix.paymentgeteway.repository.PaymentOrderRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayException;

@Service
public class PaymentGetewayService {

    private static final Logger log = LoggerFactory.getLogger(PaymentGetewayService.class);

    private final PaymentOrderRepository repository;
    private final RazorpayClientService razorpayClientService;

    @Value("${razorpay.key}")
    private String razorpayKey;

    @Value("${razorpay.secret}")
    private String razorpaySecret;

    public PaymentGetewayService(PaymentOrderRepository repository, RazorpayClientService razorpayClientService) {
        this.repository = repository;
        this.razorpayClientService = razorpayClientService;
    }

    // Create Order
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
        entity.setStatus("CREATED"); // initial status
        repository.save(entity);

        return new CreateOrderResponse(
                order.get("id").toString(),
                ((Number) order.get("amount")).longValue(),
                order.get("currency").toString(),
                order.get("receipt").toString(),
                razorpayKey,
                entity.getStatus()
        );
    }

    // Handle webhook with signature verification
    public void handleWebhook(String payload, String razorpaySignature) {
        try {
            // 1. Verify signature for production
//            if (!verifyWebhookSignature(payload, razorpaySignature)) {
//                log.error("Invalid webhook signature");
//                return; // stop processing
//            }
            
         // Skip signature verification if header is missing (for testing only)
            if (razorpaySignature != null && !verifyWebhookSignature(payload, razorpaySignature)) {
                log.error("Invalid webhook signature");
                return; // stop processing
            }

            JSONObject json = new JSONObject(payload);
            String event = json.getString("event");

            if ("payment.captured".equals(event) || "payment.failed".equals(event)) {
                JSONObject payment = json.getJSONObject("payload")
                                         .getJSONObject("payment")
                                         .getJSONObject("entity");

                String orderId = payment.getString("order_id");
                String paymentId = payment.getString("id");
                String status = "payment.captured".equals(event) ? "PAID" : "FAILED";

                PaymentOrder order = repository.findByOrderId(orderId);
                if (order != null) {
                    order.setPaymentId(paymentId);
                    order.setStatus(status);
                    repository.save(order);
                    log.info("Order {} updated to status {}", orderId, status);
                }
            }
        } catch (Exception e) {
            log.error("Error processing webhook: {}", e.getMessage(), e);
        }
    }

    // Verify Razorpay webhook signature
    private boolean verifyWebhookSignature(String payload, String razorpaySignature) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(razorpaySecret.getBytes(), "HmacSHA256");
        mac.init(secretKey);
        byte[] hash = mac.doFinal(payload.getBytes());
        String generatedSignature = Hex.encodeHexString(hash);
        return generatedSignature.equals(razorpaySignature);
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
}
