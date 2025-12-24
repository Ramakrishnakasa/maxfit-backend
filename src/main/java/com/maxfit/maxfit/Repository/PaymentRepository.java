package com.maxfit.maxfit.Repository;

import com.maxfit.maxfit.Entity.Order;
import com.maxfit.maxfit.Entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);
    List<Payment> findByOrder(Order order);
}
