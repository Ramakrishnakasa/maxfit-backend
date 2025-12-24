package com.maxfit.maxfit.Controller;

import com.maxfit.maxfit.DTO.InitiatePaymentRequest;
import com.maxfit.maxfit.DTO.InitiatePaymentResponse;
import com.maxfit.maxfit.services.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // ===============================
    // 1️⃣ Initiate Payment (Frontend)
    // ===============================
    @PostMapping("/initiate")
    public ResponseEntity<InitiatePaymentResponse> initiatePayment(
            @RequestBody InitiatePaymentRequest request
    ) {

        System.out.println(request.getOrderId()+"eee");

        InitiatePaymentResponse response =
                paymentService.initiatePayment(request.getOrderId());

        return ResponseEntity.ok(response);
    }

    // ==================================
    // 2️⃣ Payment Webhook (Gateway only)
    // ==================================

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestBody Map<String, Object> payload,
            @RequestHeader Map<String, String> headers
    ) {
        paymentService.handleWebhook(payload, headers);
        return ResponseEntity.ok("OK");
    }

    // ==================================
    // 3️⃣ Get Payments for an Order
    // ==================================
    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getPaymentsForOrder(
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(
                paymentService.getPaymentsForOrder(orderId)
        );
    }
}
