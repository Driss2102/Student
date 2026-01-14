package com.internship.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.internship.entity.Filiere;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Slf4j
@Repository
@Profile("!local")
@RequiredArgsConstructor
public class FirestoreFiliereRepository implements FiliereRepository {

    private static final String COLLECTION_NAME = "filieres";
    private final Firestore firestore;

    public Filiere save(Filiere filiere) throws ExecutionException, InterruptedException {
        DocumentReference docRef;

        if (filiere.getId() == null || filiere.getId().isEmpty()) {
            docRef = firestore.collection(COLLECTION_NAME).document();
            filiere.setId(docRef.getId());
        } else {
            docRef = firestore.collection(COLLECTION_NAME).document(filiere.getId());
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", filiere.getId());
        data.put("name", filiere.getName());
        data.put("level", filiere.getLevel());

        ApiFuture<WriteResult> result = docRef.set(data);
        result.get();

        return filiere;
    }

    public Optional<Filiere> findById(String id) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(id);
        ApiFuture<DocumentSnapshot> future = docRef.get();
        DocumentSnapshot document = future.get();

        if (document.exists()) {
            return Optional.of(documentToFiliere(document));
        }
        return Optional.empty();
    }

    public List<Filiere> findAll() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME).get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<Filiere> filieres = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            filieres.add(documentToFiliere(document));
        }
        return filieres;
    }

    public List<Filiere> findByLevel(String level) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("level", level);
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<Filiere> filieres = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            filieres.add(documentToFiliere(document));
        }
        return filieres;
    }

    public void deleteById(String id) throws ExecutionException, InterruptedException {
        ApiFuture<WriteResult> result = firestore.collection(COLLECTION_NAME).document(id).delete();
        result.get();
    }

    public boolean existsById(String id) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(id);
        ApiFuture<DocumentSnapshot> future = docRef.get();
        return future.get().exists();
    }

    private Filiere documentToFiliere(DocumentSnapshot document) {
        return Filiere.builder()
                .id(document.getId())
                .name(document.getString("name"))
                .level(document.getString("level"))
                .build();
    }
}
