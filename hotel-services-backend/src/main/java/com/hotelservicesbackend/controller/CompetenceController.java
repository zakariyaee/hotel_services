package com.hotelservicesbackend.controller;

import com.hotelservicesbackend.dto.competence.*;
import com.hotelservicesbackend.service.CompetenceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/competences")
public class CompetenceController {

    private final CompetenceService service;

    public CompetenceController(CompetenceService service) {
        this.service = service;
    }

    @GetMapping
    public List<CompetenceResponse> getAll() {
        return service.findAll();
    }

    @PostMapping
    public ResponseEntity<CompetenceResponse> create(@Valid @RequestBody CompetenceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public CompetenceResponse update(@PathVariable Long id, @Valid @RequestBody CompetenceRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
