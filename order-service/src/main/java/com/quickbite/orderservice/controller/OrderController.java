
package com.quickbite.orderservice.controller;

import com.quickbite.orderservice.model.Order;
import com.quickbite.orderservice.service.OrderService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    // Create order for logged-in customer
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Order o) {

        if (o.getItem() == null
                || o.getItem().isBlank()
                || o.getQuantity() == null
                || o.getQuantity() <= 0
                || o.getDeliveryAddress() == null
                || o.getDeliveryAddress().isBlank()
                || o.getTotalAmount() == null
                || o.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {

            return ResponseEntity.badRequest()
                    .body("Invalid order details");
        }

        try {
            Order saved = service.create(o);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(saved);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(
                    HttpStatus.SERVICE_UNAVAILABLE)
                    .body(e.getMessage());
        }
    }

    // Get only logged-in customer's orders
    @GetMapping
    public List<Order> all() {
        return service.all();
    }

    // Get active order counts per restaurant
    @GetMapping("/demand")
    public Map<Long, Long> demand() {
        return service.getRestaurantDemand();
    }

    // Get order by ID only if it belongs to logged-in customer
    @GetMapping("/{id}")
    public ResponseEntity<Order> find(@PathVariable Long id) {

        Order o = service.find(id);

        if (o == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(o);
    }

    // Update own order status
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> status(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String s = body.get("status");

        if (s == null || !List.of(
                "PLACED",
                "CONFIRMED",
                "PREPARING",
                "OUT_FOR_DELIVERY",
                "DELIVERED",
                "CANCELLED"
        ).contains(s.toUpperCase())) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid order status"));
        }

        try {
            Order o = service.status(id, s);

            if (o == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(o);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Delete own order
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        if (service.delete(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
