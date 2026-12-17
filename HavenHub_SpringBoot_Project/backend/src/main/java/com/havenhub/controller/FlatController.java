package com.havenhub.controller;

import com.havenhub.entity.Flat;
import com.havenhub.repository.FlatRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/flats")
public class FlatController {
    private final FlatRepository repository;

    public FlatController(FlatRepository repository) { this.repository = repository; }

    @GetMapping
    public List<Flat> getAll() { return repository.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Flat> getById(@PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Flat create(@RequestBody Flat item) { item.setId(null); return repository.save(item); }

    @PutMapping("/{id}")
    public ResponseEntity<Flat> update(@PathVariable Long id, @RequestBody Flat item) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        item.setId(id); return ResponseEntity.ok(repository.save(item));
    }

    @PatchMapping("/{id}/vacate")
    public ResponseEntity<Flat> vacate(@PathVariable Long id) {
        return repository.findById(id).map(flat -> {
            flat.setStatus("Vacant");
            flat.setResidentName(null);
            return ResponseEntity.ok(repository.save(flat));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return repository.findById(id).map(flat -> {
            if ("Occupied".equalsIgnoreCase(flat.getStatus())) {
                return ResponseEntity.badRequest().body("Vacate the flat before deleting it.");
            }
            repository.delete(flat);
            return ResponseEntity.noContent().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
