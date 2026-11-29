
package com.quickbite.paymentservice.service;

import com.quickbite.paymentservice.model.Payment;
import com.quickbite.paymentservice.repository.PaymentRepository;

import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RestTemplate restTemplate;

    public PaymentService(
            PaymentRepository paymentRepository,
            RestTemplate restTemplate) {
        this.paymentRepository = paymentRepository;
        this.restTemplate = restTemplate;
    }

    private String getCurrentUsername() {
        JwtAuthenticationToken auth =
                (JwtAuthenticationToken) SecurityContextHolder
                        .getContext().getAuthentication();

        return auth.getToken().getSubject();
    }

    private HttpHeaders authHeaders() {
        JwtAuthenticationToken auth =
                (JwtAuthenticationToken) SecurityContextHolder
                        .getContext().getAuthentication();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(auth.getToken().getTokenValue());
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    // Verify that the order belongs to the logged-in customer
    private Map verifyOrderOwnership(Long orderId) {

        try {
            HttpEntity<Void> request =
                    new HttpEntity<>(authHeaders());

            ResponseEntity<Map> response = restTemplate.exchange(
                    "http://localhost:8083/api/orders/" + orderId,
                    HttpMethod.GET,
                    request,
                    Map.class);

            return response.getBody();

        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException(
                    "Order not found or does not belong to you");
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not verify order ownership", e);
        }
    }

    // Create payment
    @Transactional
    public Payment create(Payment p) {

        String username = getCurrentUsername();

        if (paymentRepository.existsByOrderId(p.getOrderId())) {
            throw new IllegalStateException(
                    "Payment already exists for Order ID: "
                            + p.getOrderId());
        }

        Map order = verifyOrderOwnership(p.getOrderId());

        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }

        Object orderAmount = order.get("totalAmount");

        if (orderAmount == null
                || p.getAmount().compareTo(
                        new java.math.BigDecimal(orderAmount.toString())) != 0) {
            throw new IllegalArgumentException(
                    "Payment amount does not match order amount");
        }

        p.setCustomerName(username);

        if (p.getStatus() == null || p.getStatus().isBlank()) {
            p.setStatus("PENDING");
        }

        p.setCreatedAt(LocalDateTime.now());

        return paymentRepository.save(p);
    }

    // Get only logged-in customer's payments
    public List<Payment> all() {
        return paymentRepository.findAllByCustomerName(
                getCurrentUsername());
    }

    // Get payment only if it belongs to logged-in customer
    public Payment find(Long id) {
        return paymentRepository
                .findByIdAndCustomerName(id, getCurrentUsername())
                .orElse(null);
    }

    // Update only logged-in customer's payment
    public Payment updateStatus(Long id, String status) {

        Payment p = paymentRepository
                .findByIdAndCustomerName(id, getCurrentUsername())
                .orElse(null);

        if (p != null) {
            p.setStatus(status);
            return paymentRepository.save(p);
        }

        return null;
    }
    public Payment updateStatusAsAdmin(Long id, String status) {

        Payment payment = paymentRepository.findById(id)
                .orElse(null);

        if (payment == null) {
            return null;
        }

        payment.setStatus(status);

        return paymentRepository.save(payment);
    }
}
