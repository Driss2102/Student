package com.internship.repository;

import com.internship.entity.Filiere;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

public interface FiliereRepository {
    Filiere save(Filiere filiere) throws ExecutionException, InterruptedException;
    Optional<Filiere> findById(String id) throws ExecutionException, InterruptedException;
    List<Filiere> findAll() throws ExecutionException, InterruptedException;
    List<Filiere> findByLevel(String level) throws ExecutionException, InterruptedException;
    void deleteById(String id) throws ExecutionException, InterruptedException;
    boolean existsById(String id) throws ExecutionException, InterruptedException;
}
