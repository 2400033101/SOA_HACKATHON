
package com.quickbite.paymentservice.controller;

import com.quickbite.paymentservice.model.Payment;
import com.quickbite.paymentservice.service.PaymentService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    @Value("${payment.admin.key}")
    private String adminKey;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Payment p) {

        if (p.getOrderId() == null || p.getAmount() == null ||
            p.getMethod() == null || p.getMethod().isBlank() ||
            p.getAmount().signum() <= 0) {

            return ResponseEntity.badRequest()
                    .body("Invalid payment details");
        }

        try {
            Payment payment = service.create(p);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(payment);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    @GetMapping
    public List<Payment> all() {
        return service.all();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> find(@PathVariable Long id) {

        Payment p = service.find(id);

        return p == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(p);
    }

    // Customers are not allowed to update payment status
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus() {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Customers cannot update payment status");
    }

    // Admin-only payment status update
    @PatchMapping("/{id}/admin-status")
    public ResponseEntity<?> updateStatusAsAdmin(
            @PathVariable Long id,
            @RequestHeader(value = "X-ADMIN-KEY", required = false)
            String providedKey,
            @RequestBody Map<String, String> body) {

        if (providedKey == null ||
            !MessageDigest.isEqual(
                adminKey.getBytes(StandardCharsets.UTF_8),
                providedKey.getBytes(StandardCharsets.UTF_8))) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Invalid admin key");
        }

        String status = body.get("status");

        if (status == null ||
            !(status.equals("SUCCESS") || status.equals("FAILED"))) {

            return ResponseEntity.badRequest()
                    .body("Status must be SUCCESS or FAILED");
        }

        Payment payment = service.updateStatusAsAdmin(id, status);

        if (payment == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(payment);
    }
}
