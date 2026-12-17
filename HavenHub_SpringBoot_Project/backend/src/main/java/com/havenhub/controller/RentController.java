package com.havenhub.controller;

import com.havenhub.entity.Rent;
import com.havenhub.repository.RentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/rents")
public class RentController {
    private final RentRepository repository;

    public RentController(RentRepository repository) { this.repository = repository; }

    @GetMapping
    public List<Rent> getAll() { return repository.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Rent> getById(@PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Rent create(@RequestBody Rent item) { item.setId(null); return repository.save(item); }

    @PutMapping("/{id}")
    public ResponseEntity<Rent> update(@PathVariable Long id, @RequestBody Rent item) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        item.setId(id); return ResponseEntity.ok(repository.save(item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id); return ResponseEntity.noContent().build();
    }
}
