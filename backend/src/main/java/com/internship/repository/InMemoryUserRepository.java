package com.internship.repository;

import com.internship.entity.Role;
import com.internship.entity.User;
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
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> users = new ConcurrentHashMap<>();

    @Override
    public User save(User user) throws ExecutionException, InterruptedException {
        if (user.getUid() == null || user.getUid().isEmpty()) {
            user.setUid(UUID.randomUUID().toString());
        }
        users.put(user.getUid(), user);
        log.debug("Saved user: {}", user.getEmail());
        return user;
    }

    @Override
    public Optional<User> findById(String uid) throws ExecutionException, InterruptedException {
        return Optional.ofNullable(users.get(uid));
    }

    @Override
    public Optional<User> findByEmail(String email) throws ExecutionException, InterruptedException {
        return users.values().stream()
                .filter(u -> email.equals(u.getEmail()))
                .findFirst();
    }

    @Override
    public List<User> findAll() throws ExecutionException, InterruptedException {
        return new ArrayList<>(users.values());
    }

    @Override
    public List<User> findByRole(Role role) throws ExecutionException, InterruptedException {
        return users.values().stream()
                .filter(u -> role.equals(u.getRole()))
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findByFiliereId(String filiereId) throws ExecutionException, InterruptedException {
        return users.values().stream()
                .filter(u -> u.getRole() == Role.STUDENT && filiereId.equals(u.getFiliereId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findTeachersByDepartmentId(String departmentId) throws ExecutionException, InterruptedException {
        return users.values().stream()
                .filter(u -> u.getRole() == Role.TEACHER 
                        && u.getDepartmentIds() != null 
                        && u.getDepartmentIds().contains(departmentId))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(String uid) throws ExecutionException, InterruptedException {
        users.remove(uid);
        log.debug("Deleted user: {}", uid);
    }

    @Override
    public boolean existsByEmail(String email) throws ExecutionException, InterruptedException {
        return findByEmail(email).isPresent();
    }

    @Override
    public long count() throws ExecutionException, InterruptedException {
        return users.size();
    }

    @Override
    public long countByRole(Role role) throws ExecutionException, InterruptedException {
        return users.values().stream()
                .filter(u -> role.equals(u.getRole()))
                .count();
    }
}
