
package com.quickbite.paymentservice.repository;

import com.quickbite.paymentservice.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByOrderId(Long orderId);

    List<Payment> findAllByCustomerName(String customerName);

    Optional<Payment> findByIdAndCustomerName(
            Long id, String customerName);

    Optional<Payment> findByOrderIdAndCustomerName(
            Long orderId, String customerName);
}
