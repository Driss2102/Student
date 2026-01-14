package com.internship.repository;

import com.internship.entity.Filiere;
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
public class InMemoryFiliereRepository implements FiliereRepository {

    private final Map<String, Filiere> filieres = new ConcurrentHashMap<>();

    @Override
    public Filiere save(Filiere filiere) throws ExecutionException, InterruptedException {
        if (filiere.getId() == null || filiere.getId().isEmpty()) {
            filiere.setId(UUID.randomUUID().toString());
        }
        filieres.put(filiere.getId(), filiere);
        log.debug("Saved filiere: {}", filiere.getName());
        return filiere;
    }

    @Override
    public Optional<Filiere> findById(String id) throws ExecutionException, InterruptedException {
        return Optional.ofNullable(filieres.get(id));
    }

    @Override
    public List<Filiere> findAll() throws ExecutionException, InterruptedException {
        return new ArrayList<>(filieres.values());
    }

    @Override
    public List<Filiere> findByLevel(String level) throws ExecutionException, InterruptedException {
        return filieres.values().stream()
                .filter(f -> level.equals(f.getLevel()))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(String id) throws ExecutionException, InterruptedException {
        filieres.remove(id);
        log.debug("Deleted filiere: {}", id);
    }

    @Override
    public boolean existsById(String id) throws ExecutionException, InterruptedException {
        return filieres.containsKey(id);
    }
}
