package com.internship.controller;

import com.internship.dto.*;
import com.internship.entity.InternshipStatus;
import com.internship.entity.Role;
import com.internship.entity.User;
import com.internship.service.FileStorageService;
import com.internship.service.InternshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/internships")
@RequiredArgsConstructor
@Tag(name = "Internships", description = "Internship management endpoints")
public class InternshipController {

    private final InternshipService internshipService;
    private final FileStorageService fileStorageService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all internships (Admin only)")
    public ResponseEntity<List<InternshipDTO>> getAllInternships()
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.getAllInternships());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get internship by ID")
    public ResponseEntity<InternshipDTO> getInternshipById(@PathVariable String id,
            @AuthenticationPrincipal User currentUser) throws ExecutionException, InterruptedException {

        InternshipDTO internship = internshipService.getInternshipById(id);

        // Students can only view their own internships
        if (currentUser.getRole() == Role.STUDENT
                && !internship.getStudentId().equals(currentUser.getUid())) {
            return ResponseEntity.status(403).build();
        }

        // Teachers can only view internships from their departments
        if (currentUser.getRole() == Role.TEACHER
                && !currentUser.getDepartmentIds().contains(internship.getStudentFiliereId())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(internship);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get current student's internships")
    public ResponseEntity<List<InternshipDTO>> getMyInternships(@AuthenticationPrincipal User currentUser)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.getInternshipsByStudent(currentUser.getUid()));
    }

    @GetMapping("/supervised")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Get internships supervised by current teacher")
    public ResponseEntity<List<InternshipDTO>> getSupervisedInternships(@AuthenticationPrincipal User currentUser)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.getInternshipsBySupervisor(currentUser.getUid()));
    }

    @GetMapping("/department")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Get internships for teacher's departments")
    public ResponseEntity<List<InternshipDTO>> getDepartmentInternships(@AuthenticationPrincipal User currentUser)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.getInternshipsByDepartments(currentUser.getDepartmentIds()));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Get pending internships for teacher's departments")
    public ResponseEntity<List<InternshipDTO>> getPendingInternships(@AuthenticationPrincipal User currentUser)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.getPendingInternshipsByDepartments(currentUser.getDepartmentIds()));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Get internships by status")
    public ResponseEntity<List<InternshipDTO>> getInternshipsByStatus(@PathVariable InternshipStatus status)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.getInternshipsByStatus(status));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Search internships with filters")
    public ResponseEntity<List<InternshipDTO>> searchInternships(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String year,
            @RequestParam(required = false) String company) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.searchInternships(department, status, year, company));
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Create a new internship (Students only)")
    public ResponseEntity<InternshipDTO> createInternship(@Valid @RequestBody InternshipDTO internshipDTO,
            @AuthenticationPrincipal User currentUser) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.createInternship(internshipDTO, currentUser));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update internship")
    public ResponseEntity<InternshipDTO> updateInternship(@PathVariable String id,
            @Valid @RequestBody InternshipDTO internshipDTO,
            @AuthenticationPrincipal User currentUser) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.updateInternship(id, internshipDTO, currentUser));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Submit internship for validation")
    public ResponseEntity<InternshipDTO> submitForValidation(@PathVariable String id,
            @AuthenticationPrincipal User currentUser) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.submitForValidation(id, currentUser));
    }

    @PostMapping("/{id}/validate")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Validate an internship")
    public ResponseEntity<InternshipDTO> validateInternship(@PathVariable String id,
            @Valid @RequestBody ValidationRequest request,
            @AuthenticationPrincipal User currentUser) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.validateInternship(id, request, currentUser));
    }

    @PostMapping("/{id}/refuse")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Refuse an internship")
    public ResponseEntity<InternshipDTO> refuseInternship(@PathVariable String id,
            @Valid @RequestBody RefusalRequest request,
            @AuthenticationPrincipal User currentUser) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.refuseInternship(id, request, currentUser));
    }

    @PatchMapping("/{id}/supervisor")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reassign supervisor (Admin only)")
    public ResponseEntity<InternshipDTO> reassignSupervisor(@PathVariable String id,
            @RequestParam String supervisorId) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.reassignSupervisor(id, supervisorId));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Force status change (Admin only)")
    public ResponseEntity<InternshipDTO> forceStatusChange(@PathVariable String id,
            @RequestParam InternshipStatus status) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(internshipService.forceStatusChange(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete internship")
    public ResponseEntity<Void> deleteInternship(@PathVariable String id,
            @AuthenticationPrincipal User currentUser) throws ExecutionException, InterruptedException {
        internshipService.deleteInternship(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    // File handling endpoints
    @PostMapping("/{id}/report")
    @Operation(summary = "Upload internship report (PDF)")
    public ResponseEntity<InternshipDTO> uploadReport(@PathVariable String id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User currentUser) throws ExecutionException, InterruptedException {

        InternshipDTO internship = internshipService.getInternshipById(id);

        // Students can only upload to their own internships
        if (currentUser.getRole() == Role.STUDENT
                && !internship.getStudentId().equals(currentUser.getUid())) {
            return ResponseEntity.status(403).build();
        }

        String filename = fileStorageService.storeFile(file, id);
        internshipService.updateReportPath(id, filename);

        return ResponseEntity.ok(internshipService.getInternshipById(id));
    }

    @GetMapping("/{id}/report")
    @Operation(summary = "Download internship report")
    public ResponseEntity<Resource> downloadReport(@PathVariable String id,
            @AuthenticationPrincipal User currentUser) throws ExecutionException, InterruptedException {

        InternshipDTO internship = internshipService.getInternshipById(id);

        // Students can only download their own reports
        if (currentUser.getRole() == Role.STUDENT
                && !internship.getStudentId().equals(currentUser.getUid())) {
            return ResponseEntity.status(403).build();
        }

        if (internship.getReportPath() == null || internship.getReportPath().isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = fileStorageService.loadFileAsResource(internship.getReportPath());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + internship.getReportPath() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}/report")
    @Operation(summary = "Delete internship report")
    public ResponseEntity<Void> deleteReport(@PathVariable String id,
            @AuthenticationPrincipal User currentUser) throws ExecutionException, InterruptedException {

        InternshipDTO internship = internshipService.getInternshipById(id);

        // Only admin or the student owner can delete
        if (currentUser.getRole() == Role.STUDENT
                && !internship.getStudentId().equals(currentUser.getUid())) {
            return ResponseEntity.status(403).build();
        }

        if (internship.getReportPath() != null && !internship.getReportPath().isEmpty()) {
            fileStorageService.deleteFile(internship.getReportPath());
            internshipService.updateReportPath(id, null);
        }

        return ResponseEntity.noContent().build();
    }
}
