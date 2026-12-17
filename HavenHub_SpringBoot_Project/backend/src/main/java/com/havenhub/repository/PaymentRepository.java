package com.havenhub.repository;

import com.havenhub.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByResidentNameIgnoreCase(String residentName);
}
