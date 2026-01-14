package com.internship.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.*;
import com.internship.entity.Internship;
import com.internship.entity.InternshipStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ExecutionException;

@Slf4j
@Repository
@Profile("!local")
@RequiredArgsConstructor
public class FirestoreInternshipRepository implements InternshipRepository {

    private static final String COLLECTION_NAME = "internships";
    private final Firestore firestore;

    public Internship save(Internship internship) throws ExecutionException, InterruptedException {
        DocumentReference docRef;

        if (internship.getId() == null || internship.getId().isEmpty()) {
            docRef = firestore.collection(COLLECTION_NAME).document();
            internship.setId(docRef.getId());
        } else {
            docRef = firestore.collection(COLLECTION_NAME).document(internship.getId());
        }

        ApiFuture<WriteResult> result = docRef.set(internshipToMap(internship));
        result.get();

        return internship;
    }

    public Optional<Internship> findById(String id) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(id);
        ApiFuture<DocumentSnapshot> future = docRef.get();
        DocumentSnapshot document = future.get();

        if (document.exists()) {
            return Optional.of(documentToInternship(document));
        }
        return Optional.empty();
    }

    public List<Internship> findAll() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME).get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<Internship> internships = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            internships.add(documentToInternship(document));
        }
        return internships;
    }

    public List<Internship> findByStudentId(String studentId) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("studentId", studentId);
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<Internship> internships = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            internships.add(documentToInternship(document));
        }
        return internships;
    }

    public List<Internship> findBySupervisorId(String supervisorId) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("supervisorId", supervisorId);
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<Internship> internships = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            internships.add(documentToInternship(document));
        }
        return internships;
    }

    public List<Internship> findByStatus(InternshipStatus status) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("status", status.name());
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<Internship> internships = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            internships.add(documentToInternship(document));
        }
        return internships;
    }

    public List<Internship> findByStudentFiliereId(String filiereId) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("studentFiliereId", filiereId);
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<Internship> internships = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            internships.add(documentToInternship(document));
        }
        return internships;
    }

    public List<Internship> findByStudentFiliereIdAndStatus(String filiereId, InternshipStatus status)
            throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME)
                .whereEqualTo("studentFiliereId", filiereId)
                .whereEqualTo("status", status.name());
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<Internship> internships = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            internships.add(documentToInternship(document));
        }
        return internships;
    }

    public void deleteById(String id) throws ExecutionException, InterruptedException {
        ApiFuture<WriteResult> result = firestore.collection(COLLECTION_NAME).document(id).delete();
        result.get();
    }

    public long count() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME).get();
        return future.get().size();
    }

    public long countByStatus(InternshipStatus status) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("status", status.name());
        ApiFuture<QuerySnapshot> future = query.get();
        return future.get().size();
    }

    public long countByStudentFiliereId(String filiereId) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("studentFiliereId", filiereId);
        ApiFuture<QuerySnapshot> future = query.get();
        return future.get().size();
    }

    public long countByStudentYear(String year) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME).whereEqualTo("studentYear", year);
        ApiFuture<QuerySnapshot> future = query.get();
        return future.get().size();
    }

    private Map<String, Object> internshipToMap(Internship internship) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", internship.getId());
        map.put("subject", internship.getSubject());
        map.put("description", internship.getDescription());
        map.put("companyName", internship.getCompanyName());
        map.put("city", internship.getCity());

        if (internship.getStartDate() != null) {
            map.put("startDate", Timestamp.of(Date.from(
                    internship.getStartDate().atStartOfDay(ZoneId.systemDefault()).toInstant())));
        }
        if (internship.getEndDate() != null) {
            map.put("endDate", Timestamp.of(Date.from(
                    internship.getEndDate().atStartOfDay(ZoneId.systemDefault()).toInstant())));
        }

        map.put("status", internship.getStatus().name());
        map.put("studentId", internship.getStudentId());
        map.put("supervisorId", internship.getSupervisorId());
        map.put("reportPath", internship.getReportPath());
        map.put("refusalReason", internship.getRefusalReason());
        map.put("studentName", internship.getStudentName());
        map.put("supervisorName", internship.getSupervisorName());
        map.put("studentYear", internship.getStudentYear());
        map.put("studentFiliereId", internship.getStudentFiliereId());
        map.put("studentFiliereName", internship.getStudentFiliereName());

        return map;
    }

    private Internship documentToInternship(DocumentSnapshot document) {
        Internship.InternshipBuilder builder = Internship.builder()
                .id(document.getId())
                .subject(document.getString("subject"))
                .description(document.getString("description"))
                .companyName(document.getString("companyName"))
                .city(document.getString("city"))
                .studentId(document.getString("studentId"))
                .supervisorId(document.getString("supervisorId"))
                .reportPath(document.getString("reportPath"))
                .refusalReason(document.getString("refusalReason"))
                .studentName(document.getString("studentName"))
                .supervisorName(document.getString("supervisorName"))
                .studentYear(document.getString("studentYear"))
                .studentFiliereId(document.getString("studentFiliereId"))
                .studentFiliereName(document.getString("studentFiliereName"));

        String status = document.getString("status");
        if (status != null) {
            builder.status(InternshipStatus.valueOf(status));
        }

        Timestamp startDate = document.getTimestamp("startDate");
        if (startDate != null) {
            builder.startDate(startDate.toDate().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate());
        }

        Timestamp endDate = document.getTimestamp("endDate");
        if (endDate != null) {
            builder.endDate(endDate.toDate().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate());
        }

        return builder.build();
    }
}
