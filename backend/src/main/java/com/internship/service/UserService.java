package com.internship.service;

import com.internship.dto.UserDTO;
import com.internship.entity.Filiere;
import com.internship.entity.Role;
import com.internship.entity.User;
import com.internship.exception.BadRequestException;
import com.internship.exception.ResourceNotFoundException;
import com.internship.repository.FiliereRepository;
import com.internship.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final FiliereRepository filiereRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserDTO> getAllUsers() throws ExecutionException, InterruptedException {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public UserDTO getUserById(String uid) throws ExecutionException, InterruptedException {
        User user = userRepository.findById(uid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + uid));
        return toDTO(user);
    }

    public UserDTO getUserByEmail(String email) throws ExecutionException, InterruptedException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return toDTO(user);
    }

    public List<UserDTO> getUsersByRole(Role role) throws ExecutionException, InterruptedException {
        List<User> users = userRepository.findByRole(role);
        return users.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<UserDTO> getStudentsByFiliere(String filiereId) throws ExecutionException, InterruptedException {
        List<User> users = userRepository.findByFiliereId(filiereId);
        return users.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<UserDTO> getTeachersByDepartment(String departmentId) throws ExecutionException, InterruptedException {
        List<User> users = userRepository.findTeachersByDepartmentId(departmentId);
        return users.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public UserDTO createUser(UserDTO userDTO) throws ExecutionException, InterruptedException {
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User user = User.builder()
                .email(userDTO.getEmail())
                .password(passwordEncoder.encode(userDTO.getPassword()))
                .firstName(userDTO.getFirstName())
                .lastName(userDTO.getLastName())
                .role(userDTO.getRole())
                .filiereId(userDTO.getFiliereId())
                .year(userDTO.getYear())
                .departmentIds(userDTO.getDepartmentIds())
                .build();

        User savedUser = userRepository.save(user);
        return toDTO(savedUser);
    }

    public UserDTO updateUser(String uid, UserDTO userDTO) throws ExecutionException, InterruptedException {
        User existingUser = userRepository.findById(uid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + uid));

        // Check email uniqueness if changed
        if (!existingUser.getEmail().equals(userDTO.getEmail())
                && userRepository.existsByEmail(userDTO.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        existingUser.setEmail(userDTO.getEmail());
        existingUser.setFirstName(userDTO.getFirstName());
        existingUser.setLastName(userDTO.getLastName());
        existingUser.setFiliereId(userDTO.getFiliereId());
        existingUser.setYear(userDTO.getYear());
        existingUser.setDepartmentIds(userDTO.getDepartmentIds());

        // Update password only if provided
        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }

        User updatedUser = userRepository.save(existingUser);
        return toDTO(updatedUser);
    }

    public void deleteUser(String uid) throws ExecutionException, InterruptedException {
        if (userRepository.findById(uid).isEmpty()) {
            throw new ResourceNotFoundException("User not found with id: " + uid);
        }
        userRepository.deleteById(uid);
    }

    public long countUsers() throws ExecutionException, InterruptedException {
        return userRepository.count();
    }

    public long countUsersByRole(Role role) throws ExecutionException, InterruptedException {
        return userRepository.countByRole(role);
    }

    private UserDTO toDTO(User user) {
        UserDTO dto = UserDTO.builder()
                .uid(user.getUid())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .filiereId(user.getFiliereId())
                .year(user.getYear())
                .departmentIds(user.getDepartmentIds())
                .build();

        // Get filiere name if applicable
        if (user.getFiliereId() != null && !user.getFiliereId().isEmpty()) {
            try {
                filiereRepository.findById(user.getFiliereId())
                        .ifPresent(filiere -> dto.setFiliereName(filiere.getName()));
            } catch (Exception e) {
                log.error("Error fetching filiere: {}", e.getMessage());
            }
        }

        return dto;
    }
}
