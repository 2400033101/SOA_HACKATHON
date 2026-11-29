
package com.quickbite.orderservice.service;

import com.quickbite.orderservice.model.Order;
import com.quickbite.orderservice.repository.OrderRepository;
import com.quickbite.orderservice.PaymentRequest;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.LinkedHashMap;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    public OrderService(OrderRepository orderRepository,
                        RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
    }

    // Get username from the logged-in user's JWT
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

    // Check whether restaurant exists and is open
    public boolean isRestaurantAvailable(Long restaurantId) {
        try {
            String url =
                    "http://localhost:805/api/restaurants/" + restaurantId;

            HttpEntity<Void> request =
                    new HttpEntity<>(authHeaders());

            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, request, Map.class);

            return response.getBody() != null
                    && Boolean.TRUE.equals(
                            response.getBody().get("open"));

        } catch (Exception e) {
            System.out.println(
                    "RESTAURANT CHECK ERROR: " + e.getMessage());
            return false;
        }
    }

    // Select the open restaurant with the fewest active orders
    private Long selectRestaurant() {
        try {
            String url = "http://localhost:805/api/restaurants";

            HttpEntity<Void> request =
                    new HttpEntity<>(authHeaders());

            ResponseEntity<List> response = restTemplate.exchange(
                    url, HttpMethod.GET, request, List.class);

            List<?> restaurants = response.getBody();

            if (restaurants == null || restaurants.isEmpty()) {
                throw new IllegalArgumentException(
                        "No restaurants are available");
            }

            Long selectedId = null;
            long lowestLoad = Long.MAX_VALUE;

            for (Object item : restaurants) {
                if (!(item instanceof Map)) {
                    continue;
                }

                Map<?, ?> restaurant = (Map<?, ?>) item;

                Object idValue = restaurant.get("id");
                Object openValue = restaurant.get("open");

                if (idValue == null
                        || !Boolean.TRUE.equals(openValue)) {
                    continue;
                }

                Long restaurantId =
                        Long.valueOf(idValue.toString());

                long load =
                        orderRepository
                                .countActiveOrdersByRestaurantId(
                                        restaurantId);

                Object capacityValue =
                        restaurant.get("maxOrders");

                int capacity;

                if (capacityValue == null) {
                    capacity = 10;
                } else {
                    capacity = Integer.parseInt(
                            capacityValue.toString());
                }

                if (capacity > 0
                        && load < capacity
                        && load < lowestLoad) {
                    lowestLoad = load;
                    selectedId = restaurantId;
                }
            }

            if (selectedId == null) {
                throw new IllegalArgumentException(
                        "No open restaurants are available");
            }

            return selectedId;

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not select a restaurant", e);
        }
    }

    // Check whether payment succeeded
    private boolean isPaymentSuccessful(Long orderId) {
        try {
            String url = "http://localhost:8084/api/payments";

            HttpEntity<Void> request =
                    new HttpEntity<>(authHeaders());

            ResponseEntity<List> response = restTemplate.exchange(
                    url, HttpMethod.GET, request, List.class);

            if (response.getBody() == null) {
                return false;
            }

            for (Object item : response.getBody()) {
                if (item instanceof Map) {
                    Map<?, ?> payment = (Map<?, ?>) item;

                    Object paymentOrderId = payment.get("orderId");
                    Object paymentStatus = payment.get("status");

                    if (paymentOrderId != null
                            && paymentStatus != null
                            && orderId.equals(
                                    Long.valueOf(
                                            paymentOrderId.toString()))
                            && "SUCCESS".equalsIgnoreCase(
                                    paymentStatus.toString())) {
                        return true;
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(
                    "PAYMENT STATUS CHECK ERROR: " + e.getMessage());
        }

        return false;
    }

    // Create an order for the authenticated customer
    public Order create(Order o) {

        // Never trust the customer name sent by the frontend
        o.setCustomerName(getCurrentUsername());

        if (o.getRestaurantId() == null) {
            o.setRestaurantId(selectRestaurant());
        } else if (!isRestaurantAvailable(o.getRestaurantId())) {
            throw new IllegalArgumentException(
                    "Restaurant does not exist or is closed");
        }

        if (o.getStatus() == null || o.getStatus().isBlank()) {
            o.setStatus("PLACED");
        }

        o.setCreatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(o);

        PaymentRequest payment = new PaymentRequest(
                savedOrder.getId(),
                savedOrder.getTotalAmount(),
                "UPI"
        );

        HttpEntity<PaymentRequest> request =
                new HttpEntity<>(payment, authHeaders());

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    "http://localhost:8084/api/payments",
                    request,
                    String.class
            );

            System.out.println(
                    "PAYMENT RESPONSE: " + response.getStatusCode());

        } catch (Exception e) {
            orderRepository.deleteById(savedOrder.getId());

            throw new IllegalStateException(
                    "Payment creation failed; order was removed", e);
        }

        return savedOrder;
    }

    // Get only the logged-in customer's orders
    public List<Order> all() {
        String username = getCurrentUsername();
        return orderRepository.findAllByCustomerName(username);
    }

    // Get an order only if it belongs to the logged-in customer
    public Order find(Long id) {
        String username = getCurrentUsername();

        return orderRepository
                .findByIdAndCustomerName(id, username)
                .orElse(null);
    }

    // Update status only for the logged-in customer's order
    public Order status(Long id, String status) {
        String username = getCurrentUsername();

        Optional<Order> result =
                orderRepository.findByIdAndCustomerName(id, username);

        if (result.isEmpty()) {
            return null;
        }

        Order order = result.get();

        if ("DELIVERED".equalsIgnoreCase(status)
                && !isPaymentSuccessful(id)) {
            throw new IllegalArgumentException(
                    "Cannot deliver order: payment is not SUCCESS");
        }

        order.setStatus(status.toUpperCase());
        return orderRepository.save(order);
    }

    // Count active orders for each restaurant
    public Map<Long, Long> getRestaurantDemand() {
        Map<Long, Long> demand = new LinkedHashMap<>();

        List<Order> orders = orderRepository.findAll();

        for (Order order : orders) {
            String status = order.getStatus();

            if (order.getRestaurantId() != null
                    && status != null
                    && List.of(
                            "PLACED",
                            "CONFIRMED",
                            "PREPARING",
                            "OUT_FOR_DELIVERY"
                    ).contains(status.toUpperCase())) {

                Long restaurantId = order.getRestaurantId();

                demand.put(
                        restaurantId,
                        demand.getOrDefault(restaurantId, 0L) + 1
                );
            }
        }

        return demand;
    }

    // Delete only the logged-in customer's order
    public boolean delete(Long id) {
        String username = getCurrentUsername();

        Optional<Order> result =
                orderRepository.findByIdAndCustomerName(id, username);

        if (result.isEmpty()) {
            return false;
        }

        orderRepository.delete(result.get());
        return true;
    }
}
