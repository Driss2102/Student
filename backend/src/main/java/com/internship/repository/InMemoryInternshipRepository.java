package com.internship.repository;

import com.internship.entity.Internship;
import com.internship.entity.InternshipStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@Repository
@Profile("local")
public class InMemoryInternshipRepository implements InternshipRepository {

    private final Map<String, Internship> internships = new ConcurrentHashMap<>();

    @Override
    public Internship save(Internship internship) throws ExecutionException, InterruptedException {
        if (internship.getId() == null || internship.getId().isEmpty()) {
            internship.setId(UUID.randomUUID().toString());
        }
        internships.put(internship.getId(), internship);
        log.debug("Saved internship: {}", internship.getId());
        return internship;
    }

    @Override
    public Optional<Internship> findById(String id) throws ExecutionException, InterruptedException {
        return Optional.ofNullable(internships.get(id));
    }

    @Override
    public List<Internship> findAll() throws ExecutionException, InterruptedException {
        return new ArrayList<>(internships.values());
    }

    @Override
    public List<Internship> findByStudentId(String studentId) throws ExecutionException, InterruptedException {
        return internships.values().stream()
                .filter(i -> studentId.equals(i.getStudentId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Internship> findBySupervisorId(String supervisorId) throws ExecutionException, InterruptedException {
        return internships.values().stream()
                .filter(i -> supervisorId.equals(i.getSupervisorId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Internship> findByStatus(InternshipStatus status) throws ExecutionException, InterruptedException {
        return internships.values().stream()
                .filter(i -> status.equals(i.getStatus()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Internship> findByStudentFiliereId(String filiereId) throws ExecutionException, InterruptedException {
        return internships.values().stream()
                .filter(i -> filiereId.equals(i.getStudentFiliereId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Internship> findByStudentFiliereIdAndStatus(String filiereId, InternshipStatus status)
            throws ExecutionException, InterruptedException {
        return internships.values().stream()
                .filter(i -> filiereId.equals(i.getStudentFiliereId()) && status.equals(i.getStatus()))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(String id) throws ExecutionException, InterruptedException {
        internships.remove(id);
        log.debug("Deleted internship: {}", id);
    }

    @Override
    public long count() throws ExecutionException, InterruptedException {
        return internships.size();
    }

    @Override
    public long countByStatus(InternshipStatus status) throws ExecutionException, InterruptedException {
        return internships.values().stream()
                .filter(i -> status.equals(i.getStatus()))
                .count();
    }

    @Override
    public long countByStudentFiliereId(String filiereId) throws ExecutionException, InterruptedException {
        return internships.values().stream()
                .filter(i -> filiereId.equals(i.getStudentFiliereId()))
                .count();
    }

    @Override
    public long countByStudentYear(String year) throws ExecutionException, InterruptedException {
        return internships.values().stream()
                .filter(i -> year.equals(i.getStudentYear()))
                .count();
    }
}
