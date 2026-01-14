package com.internship.repository;

import com.internship.entity.Internship;
import com.internship.entity.InternshipStatus;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

public interface InternshipRepository {
    Internship save(Internship internship) throws ExecutionException, InterruptedException;
    Optional<Internship> findById(String id) throws ExecutionException, InterruptedException;
    List<Internship> findAll() throws ExecutionException, InterruptedException;
    List<Internship> findByStudentId(String studentId) throws ExecutionException, InterruptedException;
    List<Internship> findBySupervisorId(String supervisorId) throws ExecutionException, InterruptedException;
    List<Internship> findByStatus(InternshipStatus status) throws ExecutionException, InterruptedException;
    List<Internship> findByStudentFiliereId(String filiereId) throws ExecutionException, InterruptedException;
    List<Internship> findByStudentFiliereIdAndStatus(String filiereId, InternshipStatus status) 
            throws ExecutionException, InterruptedException;
    void deleteById(String id) throws ExecutionException, InterruptedException;
    long count() throws ExecutionException, InterruptedException;
    long countByStatus(InternshipStatus status) throws ExecutionException, InterruptedException;
    long countByStudentFiliereId(String filiereId) throws ExecutionException, InterruptedException;
    long countByStudentYear(String year) throws ExecutionException, InterruptedException;
}
