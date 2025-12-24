package com.maxfit.maxfit.services;

import com.maxfit.maxfit.DTO.*;
import com.maxfit.maxfit.Entity.*;
import com.maxfit.maxfit.Repository.*;
import jakarta.transaction.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    public OrderDetailsResponse getOrderDetails(Long orderId) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderRepository.findByIdAndUser(orderId, user)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        OrderDetailsResponse response = new OrderDetailsResponse();
        response.setOrderId(order.getId());
        response.setCreatedAt(order.getCreatedAt());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus().name());

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> {
                    OrderItemResponse dto = new OrderItemResponse();
                    dto.setProductId(item.getProduct().getId());
                    dto.setProductName(item.getProduct().getName());
                    dto.setPrice(item.getPrice());
                    dto.setQuantity(item.getQuantity());
                    dto.setSubtotal(
                            item.getPrice().multiply(
                                    BigDecimal.valueOf(item.getQuantity())
                            )
                    );
                    return dto;
                })
                .toList();

        response.setItems(items);
        return response;
    }


    // ============================
    // PLACE ORDER
    // ============================
    @Transactional
    public Order placeOrder(OrderRequest request) {

        // 1️⃣ Get logged-in user
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        // 2️⃣ Create Order
        Order order = new Order();
        order.setUser(user);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.CREATED);
        order.setTotalAmount(BigDecimal.ZERO);

        orderRepository.save(order);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 3️⃣ Process each item
        for (OrderItemRequest itemReq : request.getItems()) {

            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            if (product.getStock() < itemReq.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product: " + product.getName()
                );
            }

            // 4️⃣ Reduce stock
            product.setStock(product.getStock() - itemReq.getQuantity());
            productRepository.save(product);

            // 5️⃣ Create OrderItem
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPrice(product.getPrice()); // price snapshot

            orderItemRepository.save(orderItem);

            // 6️⃣ Calculate total
            totalAmount = totalAmount.add(
                    product.getPrice()
                            .multiply(BigDecimal.valueOf(itemReq.getQuantity()))
            );
        }

        // 7️⃣ Update order total
        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }

    // ============================
    // GET LOGGED-IN USER ORDERS
    // ============================
    public List<OrderResponse> getMyOrders() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUser(user)
                .stream()
                .map(order -> {
                    OrderResponse dto = new OrderResponse();
                    dto.setId(order.getId());
                    dto.setTotalAmount(order.getTotalAmount());
                    dto.setCreatedAt(order.getCreatedAt());
                    dto.setStatus(order.getStatus().name());
                    return dto;
                })
                .toList();
    }


    // ============================
    // UPDATE ORDER STATUS (used by payment)
    // ============================
    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status);
        orderRepository.save(order);
    }
}
