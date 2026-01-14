package com.internship.controller;

import com.internship.dto.FiliereDTO;
import com.internship.service.FiliereService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/filieres")
@RequiredArgsConstructor
@Tag(name = "Filieres", description = "Department/Filiere management endpoints")
public class FiliereController {

    private final FiliereService filiereService;

    @GetMapping
    @Operation(summary = "Get all filieres")
    public ResponseEntity<List<FiliereDTO>> getAllFilieres() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(filiereService.getAllFilieres());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get filiere by ID")
    public ResponseEntity<FiliereDTO> getFiliereById(@PathVariable String id)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(filiereService.getFiliereById(id));
    }

    @GetMapping("/level/{level}")
    @Operation(summary = "Get filieres by level")
    public ResponseEntity<List<FiliereDTO>> getFilieresByLevel(@PathVariable String level)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(filiereService.getFilieresByLevel(level));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new filiere (Admin only)")
    public ResponseEntity<FiliereDTO> createFiliere(@Valid @RequestBody FiliereDTO filiereDTO)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(filiereService.createFiliere(filiereDTO));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update filiere (Admin only)")
    public ResponseEntity<FiliereDTO> updateFiliere(@PathVariable String id,
            @Valid @RequestBody FiliereDTO filiereDTO) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(filiereService.updateFiliere(id, filiereDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete filiere (Admin only)")
    public ResponseEntity<Void> deleteFiliere(@PathVariable String id)
            throws ExecutionException, InterruptedException {
        filiereService.deleteFiliere(id);
        return ResponseEntity.noContent().build();
    }
}
