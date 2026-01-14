package com.internship.controller;

import com.internship.dto.RegisterRequest;
import com.internship.dto.UserDTO;
import com.internship.entity.Role;
import com.internship.service.AuthService;
import com.internship.service.UserService;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management endpoints")
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all users (Admin only)")
    public ResponseEntity<List<UserDTO>> getAllUsers() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{uid}")
    @PreAuthorize("hasRole('ADMIN') or #uid == authentication.principal.uid")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<UserDTO> getUserById(@PathVariable String uid)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(userService.getUserById(uid));
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Get users by role")
    public ResponseEntity<List<UserDTO>> getUsersByRole(@PathVariable Role role)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(userService.getUsersByRole(role));
    }

    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Get all students")
    public ResponseEntity<List<UserDTO>> getStudents() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(userService.getUsersByRole(Role.STUDENT));
    }

    @GetMapping("/teachers")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Get all teachers")
    public ResponseEntity<List<UserDTO>> getTeachers() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(userService.getUsersByRole(Role.TEACHER));
    }

    @GetMapping("/students/filiere/{filiereId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Get students by filiere")
    public ResponseEntity<List<UserDTO>> getStudentsByFiliere(@PathVariable String filiereId)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(userService.getStudentsByFiliere(filiereId));
    }

    @GetMapping("/teachers/department/{departmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Get teachers by department")
    public ResponseEntity<List<UserDTO>> getTeachersByDepartment(@PathVariable String departmentId)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(userService.getTeachersByDepartment(departmentId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new user (Admin only)")
    public ResponseEntity<?> createUser(@Valid @RequestBody RegisterRequest request)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(authService.register(request));
    }

    @PutMapping("/{uid}")
    @PreAuthorize("hasRole('ADMIN') or #uid == authentication.principal.uid")
    @Operation(summary = "Update user")
    public ResponseEntity<UserDTO> updateUser(@PathVariable String uid, @Valid @RequestBody UserDTO userDTO)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(userService.updateUser(uid, userDTO));
    }

    @DeleteMapping("/{uid}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete user (Admin only)")
    public ResponseEntity<Void> deleteUser(@PathVariable String uid)
            throws ExecutionException, InterruptedException {
        userService.deleteUser(uid);
        return ResponseEntity.noContent().build();
    }
}
