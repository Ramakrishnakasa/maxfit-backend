package com.maxfit.maxfit.services;

import com.maxfit.maxfit.DTO.InitiatePaymentResponse;
import com.maxfit.maxfit.Entity.*;
import com.maxfit.maxfit.Repository.OrderRepository;
import com.maxfit.maxfit.Repository.PaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public PaymentService(OrderRepository orderRepository,
                          PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    // =====================================
    // 1️⃣ Initiate Payment
    // =====================================
    @Transactional
    public InitiatePaymentResponse initiatePayment(Long orderId) {

        // 1. Fetch order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found"));

        // 2. Validate order state
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException(
                    "Payment not allowed for order status: " + order.getStatus()
            );
        }

        // 3. Create payment record (INITIATED)
      Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setStatus(PaymentStatus.INITIATED);
        payment.setGateway("DUMMY"); // Razorpay / Stripe later
        payment.setCreatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        // 4. Simulate gateway order creation
        // (Later this will be Razorpay/Stripe API call)
        String fakeGatewayOrderId = "gw_order_" + payment.getId();

        payment.setGatewayOrderId(fakeGatewayOrderId);
        paymentRepository.save(payment);

        // 5. Build response for frontend
        InitiatePaymentResponse response = new InitiatePaymentResponse();
        response.setPaymentId(payment.getId());
        response.setGateway(payment.getGateway());
        response.setGatewayOrderId(fakeGatewayOrderId);
        response.setAmount(payment.getAmount());
        response.setCurrency("INR");

        return response;
    }

    // =====================================
    // 2️⃣ Handle Webhook (Gateway callback)
    // =====================================
    @Transactional
    public void handleWebhook(Map<String, Object> payload,
                              Map<String, String> headers) {

        /*
         Payload example (dummy for now):
         {
           "gatewayOrderId": "gw_order_12",
           "status": "SUCCESS"
         }
        */

        String gatewayOrderId = (String) payload.get("gatewayOrderId");
        String status = (String) payload.get("status");

        Payment payment = paymentRepository.findByGatewayOrderId(gatewayOrderId)
                .orElseThrow(() -> new IllegalStateException("Payment not found"));

        // Idempotency check
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return; // already processed
        }

        Order order = payment.getOrder();

        if ("SUCCESS".equalsIgnoreCase(status)) {

            payment.setStatus(PaymentStatus.SUCCESS);
            order.setStatus(OrderStatus.PAID);

        } else {

            payment.setStatus(PaymentStatus.FAILED);
            // Order remains CREATED (retry allowed)
        }

        paymentRepository.save(payment);
        orderRepository.save(order);
    }

    // =====================================
    // 3️⃣ Get payments for an order
    // =====================================
    public List<Payment> getPaymentsForOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found"));

        return paymentRepository.findByOrder(order);
    }
}
