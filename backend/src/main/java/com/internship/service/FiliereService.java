package com.internship.service;

import com.internship.dto.FiliereDTO;
import com.internship.entity.Filiere;
import com.internship.exception.ResourceNotFoundException;
import com.internship.repository.FiliereRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FiliereService {

    private final FiliereRepository filiereRepository;

    public List<FiliereDTO> getAllFilieres() throws ExecutionException, InterruptedException {
        List<Filiere> filieres = filiereRepository.findAll();
        return filieres.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public FiliereDTO getFiliereById(String id) throws ExecutionException, InterruptedException {
        Filiere filiere = filiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filiere not found with id: " + id));
        return toDTO(filiere);
    }

    public List<FiliereDTO> getFilieresByLevel(String level) throws ExecutionException, InterruptedException {
        List<Filiere> filieres = filiereRepository.findByLevel(level);
        return filieres.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public FiliereDTO createFiliere(FiliereDTO filiereDTO) throws ExecutionException, InterruptedException {
        Filiere filiere = Filiere.builder()
                .name(filiereDTO.getName())
                .level(filiereDTO.getLevel())
                .build();

        Filiere savedFiliere = filiereRepository.save(filiere);
        return toDTO(savedFiliere);
    }

    public FiliereDTO updateFiliere(String id, FiliereDTO filiereDTO) throws ExecutionException, InterruptedException {
        if (!filiereRepository.existsById(id)) {
            throw new ResourceNotFoundException("Filiere not found with id: " + id);
        }

        Filiere filiere = Filiere.builder()
                .id(id)
                .name(filiereDTO.getName())
                .level(filiereDTO.getLevel())
                .build();

        Filiere updatedFiliere = filiereRepository.save(filiere);
        return toDTO(updatedFiliere);
    }

    public void deleteFiliere(String id) throws ExecutionException, InterruptedException {
        if (!filiereRepository.existsById(id)) {
            throw new ResourceNotFoundException("Filiere not found with id: " + id);
        }
        filiereRepository.deleteById(id);
    }

    private FiliereDTO toDTO(Filiere filiere) {
        return FiliereDTO.builder()
                .id(filiere.getId())
                .name(filiere.getName())
                .level(filiere.getLevel())
                .build();
    }
}
