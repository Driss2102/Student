package com.internship.config;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.internship.entity.Filiere;
import com.internship.entity.Internship;
import com.internship.entity.InternshipStatus;
import com.internship.entity.Role;
import com.internship.entity.User;
import com.internship.repository.FiliereRepository;
import com.internship.repository.InternshipRepository;
import com.internship.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Configuration
@Profile("!local")
@RequiredArgsConstructor
@Slf4j
public class FirebaseInitialDataConfig {

    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initFirebaseData(UserRepository userRepository,
            FiliereRepository filiereRepository,
            InternshipRepository internshipRepository) {
        return args -> {
            try {
                // Check if data already exists
                long userCount = userRepository.count();
                if (userCount > 0) {
                    log.info("Firebase database already contains {} users. Skipping initialization.", userCount);
                    return;
                }

                log.info("=== Initializing Firebase Database with Sample Data ===");

                // Create Filieres
                Filiere softwareEng = createFiliere(filiereRepository, "Software Engineering", "Master");
                Filiere dataScience = createFiliere(filiereRepository, "Data Science", "Master");
                Filiere cybersecurity = createFiliere(filiereRepository, "Cybersecurity", "Master");

                // Create Admin User
                User admin = createUser(userRepository,
                        "admin@school.edu", "admin123", "Admin", "System", Role.ADMIN, null, null, null);

                // Create Teachers
                User teacher1 = createUser(userRepository,
                        "teacher1@school.edu", "teacher123", "Jean", "Dupont", Role.TEACHER,
                        null, null, List.of(softwareEng.getId(), dataScience.getId()));
                User teacher2 = createUser(userRepository,
                        "teacher2@school.edu", "teacher123", "Marie", "Martin", Role.TEACHER,
                        null, null, List.of(cybersecurity.getId()));

                // Create Students
                User student1 = createUser(userRepository,
                        "student1@school.edu", "student123", "Pierre", "Bernard", Role.STUDENT,
                        softwareEng.getId(), "M1", null);
                User student2 = createUser(userRepository,
                        "student2@school.edu", "student123", "Sophie", "Petit", Role.STUDENT,
                        dataScience.getId(), "M2", null);
                User student3 = createUser(userRepository,
                        "student3@school.edu", "student123", "Lucas", "Moreau", Role.STUDENT,
                        cybersecurity.getId(), "M1", null);

                // Create Sample Internships
                createInternship(internshipRepository, student1, softwareEng, teacher1,
                        "Full Stack Development Internship",
                        "Develop a web application using Spring Boot and React",
                        "TechCorp Solutions", "Paris", "M. Robert Tech",
                        LocalDate.now().plusDays(30), LocalDate.now().plusMonths(6),
                        InternshipStatus.VALIDATED);

                createInternship(internshipRepository, student2, dataScience, teacher1,
                        "Data Analysis Internship",
                        "Analyze customer data and build predictive models",
                        "DataInsight Inc.", "Lyon", "Dr. Sarah Data",
                        LocalDate.now().plusDays(15), LocalDate.now().plusMonths(4),
                        InternshipStatus.PENDING_VALIDATION);

                createInternship(internshipRepository, student3, cybersecurity, teacher2,
                        "Security Audit Internship",
                        "Perform security assessments and penetration testing",
                        "SecureNet Corp", "Marseille", "John Security",
                        LocalDate.now().plusDays(45), LocalDate.now().plusMonths(5),
                        InternshipStatus.DRAFT);

                log.info("=== Firebase Database Initialized Successfully ===");
                log.info("Test Accounts:");
                log.info("  Admin: admin@school.edu / admin123");
                log.info("  Teacher: teacher1@school.edu / teacher123");
                log.info("  Teacher: teacher2@school.edu / teacher123");
                log.info("  Student: student1@school.edu / student123");
                log.info("  Student: student2@school.edu / student123");
                log.info("  Student: student3@school.edu / student123");

            } catch (Exception e) {
                log.error("Error initializing Firebase data: {}", e.getMessage(), e);
            }
        };
    }

    private Filiere createFiliere(FiliereRepository repo, String name, String level)
            throws ExecutionException, InterruptedException {
        Filiere filiere = Filiere.builder()
                .name(name)
                .level(level)
                .build();
        Filiere saved = repo.save(filiere);
        log.info("Created Filiere: {} ({})", saved.getName(), saved.getId());
        return saved;
    }

    private User createUser(UserRepository repo, String email, String password,
            String firstName, String lastName, Role role,
            String filiereId, String year, List<String> departmentIds)
            throws ExecutionException, InterruptedException {
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .firstName(firstName)
                .lastName(lastName)
                .role(role)
                .filiereId(filiereId)
                .year(year)
                .departmentIds(departmentIds)
                .build();
        User saved = repo.save(user);
        log.info("Created User: {} {} ({})", saved.getFirstName(), saved.getLastName(), saved.getEmail());
        return saved;
    }

    private Internship createInternship(InternshipRepository repo, User student,
            Filiere filiere, User supervisor,
            String subject, String description,
            String company, String city, String supervisorName,
            LocalDate startDate, LocalDate endDate,
            InternshipStatus status)
            throws ExecutionException, InterruptedException {
        Internship internship = Internship.builder()
                .studentId(student.getUid())
                .studentName(student.getFullName())
                .studentFiliereId(filiere.getId())
                .studentFiliereName(filiere.getName())
                .studentYear(student.getYear())
                .subject(subject)
                .description(description)
                .companyName(company)
                .city(city)
                .startDate(startDate)
                .endDate(endDate)
                .status(status)
                .supervisorId(supervisor.getUid())
                .supervisorName(supervisor.getFullName())
                .build();
        Internship saved = repo.save(internship);
        log.info("Created Internship: {} for student {}", saved.getSubject(), saved.getStudentName());
        return saved;
    }
}
