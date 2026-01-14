package com.internship.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Internship {

    private String id;
    private String subject;
    private String description;
    private String companyName;
    private String city;
    private LocalDate startDate;
    private LocalDate endDate;
    private InternshipStatus status;
    private String studentId;
    private String supervisorId;        // Assigned upon validation
    private String reportPath;          // Path to local file
    private String refusalReason;       // Mandatory if status is REFUSED

    // Transient fields for display purposes
    private String studentName;
    private String supervisorName;
    private String studentYear;
    private String studentFiliereId;
    private String studentFiliereName;
}
