package com.internship.controller;

import com.internship.dto.StatsDTO;
import com.internship.service.InternshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@Tag(name = "Statistics", description = "Dashboard statistics endpoints")
public class StatsController {

    private final InternshipService internshipService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<StatsDTO> getStats() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.getStats());
    }
}
