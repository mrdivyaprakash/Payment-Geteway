package com.nimblix.paymentgeteway.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.nimblix.paymentgeteway.dto.CreateOrderRequest;
import com.nimblix.paymentgeteway.dto.CreateOrderResponse;
import com.nimblix.paymentgeteway.model.PaymentOrder;
import com.nimblix.paymentgeteway.service.PaymentGetewayService;
import com.razorpay.RazorpayException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payment")
public class PaymentGetewayController {
	
    private final PaymentGetewayService paymentGetewayService;

    @Autowired
    public PaymentGetewayController(PaymentGetewayService paymentGetewayService) {
        this.paymentGetewayService = paymentGetewayService;
    }

    // Create order
    @PostMapping("/create-order")
    public ResponseEntity<CreateOrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        try {
            CreateOrderResponse response = paymentGetewayService.createOrder(request);
            return ResponseEntity.ok(response);
        } catch (RazorpayException e) {
            return ResponseEntity.status(500).build();
        }
    }
//for postman testing only
    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader(value="X-Razorpay-Signature",required = false) String signature) {

    	paymentGetewayService.handleWebhook(payload, signature);
        return ResponseEntity.ok("Webhook processed");
    }

//    @PostMapping("/webhook")
//    public ResponseEntity<String> handleWebhook(
//            @RequestBody String payload,
//            @RequestHeader("X-Razorpay-Signature") String signature) {
//
//    	paymentGetewayService.handleWebhook(payload, signature);
//        return ResponseEntity.ok("Webhook processed");
//    }

    // ------------------ Helper endpoints ------------------

    // Get all orders
    @GetMapping("/orders")
    public ResponseEntity<List<PaymentOrder>> getAllOrders() {
        List<PaymentOrder> orders = paymentGetewayService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    // Get order by orderId
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentOrder> getOrderByOrderId(@PathVariable String orderId) {
        PaymentOrder order = paymentGetewayService.getOrderByOrderId(orderId);
        if (order != null) {
            return ResponseEntity.ok(order);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete order by orderId
    @DeleteMapping("/orders/{orderId}")
    public ResponseEntity<String> deleteOrder(@PathVariable String orderId) {
        try {
        	paymentGetewayService.deleteOrder(orderId);
            return ResponseEntity.ok("Order deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error deleting order");
        }
    }
}
