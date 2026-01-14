package com.internship.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Filiere {

    private String id;
    private String name;        // e.g., "Software Engineering"
    private String level;       // e.g., "Master", "License"
}
