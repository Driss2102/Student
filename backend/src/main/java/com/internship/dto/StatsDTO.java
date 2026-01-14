package com.internship.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsDTO {

    private long totalInternships;
    private long draftCount;
    private long pendingCount;
    private long validatedCount;
    private long refusedCount;
    private Map<String, Long> countByDepartment;
    private Map<String, Long> countByYear;
    private long totalStudents;
    private long totalTeachers;
}
