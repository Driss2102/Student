package com.internship.service;

import com.internship.dto.InternshipDTO;
import com.internship.dto.RefusalRequest;
import com.internship.dto.StatsDTO;
import com.internship.dto.ValidationRequest;
import com.internship.entity.*;
import com.internship.exception.BadRequestException;
import com.internship.exception.ForbiddenException;
import com.internship.exception.ResourceNotFoundException;
import com.internship.repository.FiliereRepository;
import com.internship.repository.InternshipRepository;
import com.internship.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InternshipService {

    private final InternshipRepository internshipRepository;
    private final UserRepository userRepository;
    private final FiliereRepository filiereRepository;

    public List<InternshipDTO> getAllInternships() throws ExecutionException, InterruptedException {
        List<Internship> internships = internshipRepository.findAll();
        return internships.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public InternshipDTO getInternshipById(String id) throws ExecutionException, InterruptedException {
        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found with id: " + id));
        return toDTO(internship);
    }

    public List<InternshipDTO> getInternshipsByStudent(String studentId) throws ExecutionException, InterruptedException {
        List<Internship> internships = internshipRepository.findByStudentId(studentId);
        return internships.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<InternshipDTO> getInternshipsBySupervisor(String supervisorId) throws ExecutionException, InterruptedException {
        List<Internship> internships = internshipRepository.findBySupervisorId(supervisorId);
        return internships.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<InternshipDTO> getInternshipsByDepartment(String departmentId) throws ExecutionException, InterruptedException {
        List<Internship> internships = internshipRepository.findByStudentFiliereId(departmentId);
        return internships.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<InternshipDTO> getPendingInternshipsByDepartments(List<String> departmentIds)
            throws ExecutionException, InterruptedException {
        List<InternshipDTO> result = new ArrayList<>();
        for (String deptId : departmentIds) {
            List<Internship> internships = internshipRepository
                    .findByStudentFiliereIdAndStatus(deptId, InternshipStatus.PENDING_VALIDATION);
            result.addAll(internships.stream().map(this::toDTO).toList());
        }
        return result;
    }

    public List<InternshipDTO> getInternshipsByDepartments(List<String> departmentIds)
            throws ExecutionException, InterruptedException {
        List<InternshipDTO> result = new ArrayList<>();
        for (String deptId : departmentIds) {
            List<Internship> internships = internshipRepository.findByStudentFiliereId(deptId);
            result.addAll(internships.stream().map(this::toDTO).toList());
        }
        return result;
    }

    public List<InternshipDTO> getInternshipsByStatus(InternshipStatus status)
            throws ExecutionException, InterruptedException {
        List<Internship> internships = internshipRepository.findByStatus(status);
        return internships.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public InternshipDTO createInternship(InternshipDTO dto, User currentUser)
            throws ExecutionException, InterruptedException {

        // Ensure only students can create internships for themselves
        if (currentUser.getRole() != Role.STUDENT) {
            throw new ForbiddenException("Only students can create internships");
        }

        // Get filiere information
        String filiereName = null;
        if (currentUser.getFiliereId() != null) {
            filiereName = filiereRepository.findById(currentUser.getFiliereId())
                    .map(Filiere::getName)
                    .orElse(null);
        }

        Internship internship = Internship.builder()
                .subject(dto.getSubject())
                .description(dto.getDescription())
                .companyName(dto.getCompanyName())
                .city(dto.getCity())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .status(InternshipStatus.DRAFT)
                .studentId(currentUser.getUid())
                .studentName(currentUser.getFullName())
                .studentYear(currentUser.getYear())
                .studentFiliereId(currentUser.getFiliereId())
                .studentFiliereName(filiereName)
                .build();

        Internship savedInternship = internshipRepository.save(internship);
        return toDTO(savedInternship);
    }

    public InternshipDTO updateInternship(String id, InternshipDTO dto, User currentUser)
            throws ExecutionException, InterruptedException {

        Internship existing = internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found with id: " + id));

        // Students can only edit their own internships in DRAFT or REFUSED status
        if (currentUser.getRole() == Role.STUDENT) {
            if (!existing.getStudentId().equals(currentUser.getUid())) {
                throw new ForbiddenException("You can only edit your own internships");
            }
            if (existing.getStatus() != InternshipStatus.DRAFT
                    && existing.getStatus() != InternshipStatus.REFUSED) {
                throw new BadRequestException("Cannot edit internship with status: " + existing.getStatus());
            }
        }

        existing.setSubject(dto.getSubject());
        existing.setDescription(dto.getDescription());
        existing.setCompanyName(dto.getCompanyName());
        existing.setCity(dto.getCity());
        existing.setStartDate(dto.getStartDate());
        existing.setEndDate(dto.getEndDate());

        // If re-editing after refusal, reset status to DRAFT
        if (existing.getStatus() == InternshipStatus.REFUSED) {
            existing.setStatus(InternshipStatus.DRAFT);
            existing.setRefusalReason(null);
        }

        Internship updatedInternship = internshipRepository.save(existing);
        return toDTO(updatedInternship);
    }

    public InternshipDTO submitForValidation(String id, User currentUser)
            throws ExecutionException, InterruptedException {

        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found with id: " + id));

        // Only the student owner can submit
        if (!internship.getStudentId().equals(currentUser.getUid())) {
            throw new ForbiddenException("You can only submit your own internships");
        }

        // Can only submit from DRAFT status
        if (internship.getStatus() != InternshipStatus.DRAFT) {
            throw new BadRequestException("Can only submit internships with DRAFT status");
        }

        internship.setStatus(InternshipStatus.PENDING_VALIDATION);
        Internship updatedInternship = internshipRepository.save(internship);
        return toDTO(updatedInternship);
    }

    public InternshipDTO validateInternship(String id, ValidationRequest request, User currentUser)
            throws ExecutionException, InterruptedException {

        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found with id: " + id));

        // Check if teacher has access to this department
        if (currentUser.getRole() == Role.TEACHER) {
            if (!currentUser.getDepartmentIds().contains(internship.getStudentFiliereId())) {
                throw new ForbiddenException("You don't have access to this department");
            }
        }

        // Can only validate PENDING_VALIDATION status
        if (internship.getStatus() != InternshipStatus.PENDING_VALIDATION) {
            throw new BadRequestException("Can only validate internships with PENDING_VALIDATION status");
        }

        // Get supervisor name
        String supervisorName = userRepository.findById(request.getSupervisorId())
                .map(User::getFullName)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor not found"));

        internship.setStatus(InternshipStatus.VALIDATED);
        internship.setSupervisorId(request.getSupervisorId());
        internship.setSupervisorName(supervisorName);

        Internship updatedInternship = internshipRepository.save(internship);
        return toDTO(updatedInternship);
    }

    public InternshipDTO refuseInternship(String id, RefusalRequest request, User currentUser)
            throws ExecutionException, InterruptedException {

        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found with id: " + id));

        // Check if teacher has access to this department
        if (currentUser.getRole() == Role.TEACHER) {
            if (!currentUser.getDepartmentIds().contains(internship.getStudentFiliereId())) {
                throw new ForbiddenException("You don't have access to this department");
            }
        }

        // Can only refuse PENDING_VALIDATION status
        if (internship.getStatus() != InternshipStatus.PENDING_VALIDATION) {
            throw new BadRequestException("Can only refuse internships with PENDING_VALIDATION status");
        }

        internship.setStatus(InternshipStatus.REFUSED);
        internship.setRefusalReason(request.getReason());

        Internship updatedInternship = internshipRepository.save(internship);
        return toDTO(updatedInternship);
    }

    public InternshipDTO reassignSupervisor(String id, String supervisorId)
            throws ExecutionException, InterruptedException {

        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found with id: " + id));

        // Get supervisor name
        String supervisorName = userRepository.findById(supervisorId)
                .map(User::getFullName)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor not found"));

        internship.setSupervisorId(supervisorId);
        internship.setSupervisorName(supervisorName);

        Internship updatedInternship = internshipRepository.save(internship);
        return toDTO(updatedInternship);
    }

    public InternshipDTO forceStatusChange(String id, InternshipStatus status)
            throws ExecutionException, InterruptedException {

        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found with id: " + id));

        internship.setStatus(status);

        Internship updatedInternship = internshipRepository.save(internship);
        return toDTO(updatedInternship);
    }

    public void deleteInternship(String id, User currentUser) throws ExecutionException, InterruptedException {
        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found with id: " + id));

        // Students can only delete their own DRAFT internships
        if (currentUser.getRole() == Role.STUDENT) {
            if (!internship.getStudentId().equals(currentUser.getUid())) {
                throw new ForbiddenException("You can only delete your own internships");
            }
            if (internship.getStatus() != InternshipStatus.DRAFT) {
                throw new BadRequestException("Can only delete internships with DRAFT status");
            }
        }

        internshipRepository.deleteById(id);
    }

    public List<InternshipDTO> searchInternships(String department, String status,
            String year, String company) throws ExecutionException, InterruptedException {

        List<Internship> allInternships = internshipRepository.findAll();

        return allInternships.stream()
                .filter(i -> department == null || department.isEmpty()
                || department.equals(i.getStudentFiliereId()))
                .filter(i -> status == null || status.isEmpty()
                || status.equals(i.getStatus().name()))
                .filter(i -> year == null || year.isEmpty()
                || year.equals(i.getStudentYear()))
                .filter(i -> company == null || company.isEmpty()
                || (i.getCompanyName() != null
                && i.getCompanyName().toLowerCase().contains(company.toLowerCase())))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public StatsDTO getStats() throws ExecutionException, InterruptedException {
        long totalInternships = internshipRepository.count();
        long draftCount = internshipRepository.countByStatus(InternshipStatus.DRAFT);
        long pendingCount = internshipRepository.countByStatus(InternshipStatus.PENDING_VALIDATION);
        long validatedCount = internshipRepository.countByStatus(InternshipStatus.VALIDATED);
        long refusedCount = internshipRepository.countByStatus(InternshipStatus.REFUSED);

        long totalStudents = userRepository.countByRole(Role.STUDENT);
        long totalTeachers = userRepository.countByRole(Role.TEACHER);

        // Count by department
        Map<String, Long> countByDepartment = new HashMap<>();
        List<Filiere> filieres = filiereRepository.findAll();
        for (Filiere filiere : filieres) {
            long count = internshipRepository.countByStudentFiliereId(filiere.getId());
            if (count > 0) {
                countByDepartment.put(filiere.getName(), count);
            }
        }

        // Count by year
        Map<String, Long> countByYear = new HashMap<>();
        List<Internship> allInternships = internshipRepository.findAll();
        for (Internship internship : allInternships) {
            String studentYear = internship.getStudentYear();
            if (studentYear != null) {
                countByYear.merge(studentYear, 1L, Long::sum);
            }
        }

        return StatsDTO.builder()
                .totalInternships(totalInternships)
                .draftCount(draftCount)
                .pendingCount(pendingCount)
                .validatedCount(validatedCount)
                .refusedCount(refusedCount)
                .countByDepartment(countByDepartment)
                .countByYear(countByYear)
                .totalStudents(totalStudents)
                .totalTeachers(totalTeachers)
                .build();
    }

    public void updateReportPath(String internshipId, String reportPath)
            throws ExecutionException, InterruptedException {
        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found"));
        internship.setReportPath(reportPath);
        internshipRepository.save(internship);
    }

    private InternshipDTO toDTO(Internship internship) {
        return InternshipDTO.builder()
                .id(internship.getId())
                .subject(internship.getSubject())
                .description(internship.getDescription())
                .companyName(internship.getCompanyName())
                .city(internship.getCity())
                .startDate(internship.getStartDate())
                .endDate(internship.getEndDate())
                .status(internship.getStatus())
                .studentId(internship.getStudentId())
                .studentName(internship.getStudentName())
                .studentYear(internship.getStudentYear())
                .studentFiliereId(internship.getStudentFiliereId())
                .studentFiliereName(internship.getStudentFiliereName())
                .supervisorId(internship.getSupervisorId())
                .supervisorName(internship.getSupervisorName())
                .reportPath(internship.getReportPath())
                .refusalReason(internship.getRefusalReason())
                .build();
    }
}
