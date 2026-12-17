package com.havenhub.controller;

import com.havenhub.entity.Complaint;
import com.havenhub.repository.ComplaintRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {
    private final ComplaintRepository repository;

    public ComplaintController(ComplaintRepository repository) { this.repository = repository; }

    @GetMapping
    public List<Complaint> getAll() { return repository.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Complaint> getById(@PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Complaint create(@RequestBody Complaint item) { item.setId(null); return repository.save(item); }

    @PutMapping("/{id}")
    public ResponseEntity<Complaint> update(@PathVariable Long id, @RequestBody Complaint item) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        item.setId(id); return ResponseEntity.ok(repository.save(item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id); return ResponseEntity.noContent().build();
    }
}
