package com.internship.repository;

import com.internship.entity.Role;
import com.internship.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

public interface UserRepository {
    User save(User user) throws ExecutionException, InterruptedException;
    Optional<User> findById(String uid) throws ExecutionException, InterruptedException;
    Optional<User> findByEmail(String email) throws ExecutionException, InterruptedException;
    List<User> findAll() throws ExecutionException, InterruptedException;
    List<User> findByRole(Role role) throws ExecutionException, InterruptedException;
    List<User> findByFiliereId(String filiereId) throws ExecutionException, InterruptedException;
    List<User> findTeachersByDepartmentId(String departmentId) throws ExecutionException, InterruptedException;
    void deleteById(String uid) throws ExecutionException, InterruptedException;
    boolean existsByEmail(String email) throws ExecutionException, InterruptedException;
    long count() throws ExecutionException, InterruptedException;
    long countByRole(Role role) throws ExecutionException, InterruptedException;
}
