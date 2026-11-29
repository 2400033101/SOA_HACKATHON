
package com.quickbite.orderservice.repository;

import com.quickbite.orderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find orders belonging to a particular customer
    List<Order> findAllByCustomerName(String customerName);

    // Find a particular order belonging to a customer
    Optional<Order> findByIdAndCustomerName(Long id, String customerName);

    @Query("""
        SELECT COUNT(o)
        FROM Order o
        WHERE o.restaurantId = :restaurantId
          AND UPPER(o.status) IN (
              'PLACED',
              'CONFIRMED',
              'PREPARING',
              'OUT_FOR_DELIVERY'
          )
        """)
    long countActiveOrdersByRestaurantId(
            @Param("restaurantId") Long restaurantId);
}
