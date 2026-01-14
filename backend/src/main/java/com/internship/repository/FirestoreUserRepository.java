package com.internship.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.internship.entity.Role;
import com.internship.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Slf4j
@Repository
@Profile("!local")
@RequiredArgsConstructor
public class FirestoreUserRepository implements UserRepository {

    private static final String COLLECTION_NAME = "users";
    private final Firestore firestore;

    public User save(User user) throws ExecutionException, InterruptedException {
        DocumentReference docRef;

        if (user.getUid() == null || user.getUid().isEmpty()) {
            docRef = firestore.collection(COLLECTION_NAME).document();
            user.setUid(docRef.getId());
        } else {
            docRef = firestore.collection(COLLECTION_NAME).document(user.getUid());
        }

        ApiFuture<WriteResult> result = docRef.set(userToMap(user));
        result.get();

        return user;
    }

    public Optional<User> findById(String uid) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(uid);
        ApiFuture<DocumentSnapshot> future = docRef.get();
        DocumentSnapshot document = future.get();

        if (document.exists()) {
            return Optional.of(documentToUser(document));
        }
        return Optional.empty();
    }

    public Optional<User> findByEmail(String email) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("email", email);
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        if (!documents.isEmpty()) {
            return Optional.of(documentToUser(documents.getFirst()));
        }
        return Optional.empty();
    }

    public List<User> findAll() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME).get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<User> users = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            users.add(documentToUser(document));
        }
        return users;
    }

    public List<User> findByRole(Role role) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("role", role.name());
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<User> users = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            users.add(documentToUser(document));
        }
        return users;
    }

    public List<User> findByFiliereId(String filiereId) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME)
                .whereEqualTo("filiereId", filiereId)
                .whereEqualTo("role", Role.STUDENT.name());
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<User> users = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            users.add(documentToUser(document));
        }
        return users;
    }

    public List<User> findTeachersByDepartmentId(String departmentId) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME)
                .whereArrayContains("departmentIds", departmentId)
                .whereEqualTo("role", Role.TEACHER.name());
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<User> users = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            users.add(documentToUser(document));
        }
        return users;
    }

    public void deleteById(String uid) throws ExecutionException, InterruptedException {
        ApiFuture<WriteResult> result = firestore.collection(COLLECTION_NAME).document(uid).delete();
        result.get();
    }

    public boolean existsByEmail(String email) throws ExecutionException, InterruptedException {
        return findByEmail(email).isPresent();
    }

    public long count() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME).get();
        return future.get().size();
    }

    public long countByRole(Role role) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("role", role.name());
        ApiFuture<QuerySnapshot> future = query.get();
        return future.get().size();
    }

    private java.util.Map<String, Object> userToMap(User user) {
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("uid", user.getUid());
        map.put("email", user.getEmail());
        map.put("password", user.getPassword());
        map.put("firstName", user.getFirstName());
        map.put("lastName", user.getLastName());
        map.put("role", user.getRole().name());
        map.put("filiereId", user.getFiliereId());
        map.put("year", user.getYear());
        map.put("departmentIds", user.getDepartmentIds());
        return map;
    }

    @SuppressWarnings("unchecked")
    private User documentToUser(DocumentSnapshot document) {
        return User.builder()
                .uid(document.getId())
                .email(document.getString("email"))
                .password(document.getString("password"))
                .firstName(document.getString("firstName"))
                .lastName(document.getString("lastName"))
                .role(Role.valueOf(document.getString("role")))
                .filiereId(document.getString("filiereId"))
                .year(document.getString("year"))
                .departmentIds((List<String>) document.get("departmentIds"))
                .build();
    }
}
