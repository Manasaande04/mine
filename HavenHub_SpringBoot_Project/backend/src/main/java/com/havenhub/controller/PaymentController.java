package com.havenhub.controller;

import com.havenhub.entity.Payment;
import com.havenhub.repository.PaymentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRepository repository;

    public PaymentController(PaymentRepository repository) { this.repository = repository; }

    @GetMapping
    public List<Payment> getAll() { return repository.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getById(@PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Resident payment submission. A submitted payment remains unverified until admin review.
    @PostMapping("/submit")
    public ResponseEntity<?> submit(@RequestBody Payment item) {
        if (item.getResidentName() == null || item.getResidentName().isBlank()
                || item.getFlatNumber() == null || item.getFlatNumber().isBlank()
                || item.getAmount() == null || item.getAmount() <= 0
                || item.getMonth() == null || item.getMonth().isBlank()
                || item.getMethod() == null || item.getMethod().isBlank()
                || item.getReference() == null || item.getReference().isBlank()
                || item.getPaymentDate() == null || item.getPaymentDate().isBlank()) {
            return ResponseEntity.badRequest().body("Resident, flat, amount, month, method, reference and payment date are required.");
        }
        item.setId(null);
        item.setStatus("Submitted");
        return ResponseEntity.ok(repository.save(item));
    }

    @GetMapping("/resident/{residentName}")
    public List<Payment> getForResident(@PathVariable String residentName) {
        return repository.findByResidentNameIgnoreCase(residentName);
    }

    @PatchMapping("/{id}/review")
    public ResponseEntity<?> review(@PathVariable Long id, @RequestParam String status) {
        if (!List.of("Paid", "Rejected").contains(status)) {
            return ResponseEntity.badRequest().body("Review status must be Paid or Rejected.");
        }
        return repository.findById(id).map(payment -> {
            if (!"Submitted".equalsIgnoreCase(payment.getStatus())) {
                return ResponseEntity.badRequest().body("Only submitted payments can be reviewed.");
            }
            payment.setStatus(status);
            return ResponseEntity.ok(repository.save(payment));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Payment> update(@PathVariable Long id, @RequestBody Payment item) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        item.setId(id); return ResponseEntity.ok(repository.save(item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id); return ResponseEntity.noContent().build();
    }
}
