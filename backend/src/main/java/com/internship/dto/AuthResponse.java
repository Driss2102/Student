package com.internship.dto;

import com.internship.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String uid;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
    private String filiereId;
    private String year;
    private List<String> departmentIds;
}
