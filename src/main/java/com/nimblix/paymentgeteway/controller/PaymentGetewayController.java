package com.nimblix.paymentgeteway.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nimblix.paymentgeteway.dto.CreateOrderRequest;
import com.nimblix.paymentgeteway.dto.CreateOrderResponse;
import com.nimblix.paymentgeteway.dto.VerifyPaymentRequest;
import com.nimblix.paymentgeteway.model.PaymentOrder;
import com.nimblix.paymentgeteway.service.PaymentGetewayService;
import com.razorpay.RazorpayException;


/**
 * Controller that exposes REST endpoints for payment operations.
 * Responsibilities:
 *  - Create orders with Razorpay
 *  - Verify payment status updates
 *  - Provide CRUD endpoints for stored PaymentOrder records
 *  - Receive webhook payloads from Razorpay
 */


@RestController
@RequestMapping("/api/payment")
public class PaymentGetewayController {

    private final PaymentGetewayService paymentGetewayService;

    public PaymentGetewayController(PaymentGetewayService paymentGetewayService) {
        this.paymentGetewayService = paymentGetewayService;
    }

    // 1. Creates a new Razorpay order
    @PostMapping("/create-order")
    public ResponseEntity<CreateOrderResponse> createOrder(@RequestBody CreateOrderRequest request)
            throws RazorpayException {
        return ResponseEntity.ok(paymentGetewayService.createOrder(request));
    }

    // 2. Verify and update payment status
    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody VerifyPaymentRequest request) {
    	paymentGetewayService.verifyAndUpdatePayment(request);
        return ResponseEntity.ok("Payment verified and status updated");
    }

    // 3. Fetch all orders
    @GetMapping("/orders")
    public ResponseEntity<List<PaymentOrder>> getAllOrders() {
        return ResponseEntity.ok(paymentGetewayService.getAllOrders());
    }

    // 4. Fetch one order
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentOrder> getOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(paymentGetewayService.getOrderByOrderId(orderId));
    }

    // 5. Delete order (admin/debug)
//    @DeleteMapping("/order/{orderId}")
//    public ResponseEntity<String> deleteOrder(@PathVariable String orderId) {
//    	paymentGetewayService.deleteOrder(orderId);
//        return ResponseEntity.ok("Order deleted successfully");
//    }

    // 6. Webhook listener from Razorpay events
    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestBody String payload) {
    	paymentGetewayService.handleWebhook(payload);
        return ResponseEntity.ok("Webhook received and processed");
    }
}
