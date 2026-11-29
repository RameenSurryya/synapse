package com.synapse.services;

import com.synapse.persistence.ProjectRepository;

import java.security.SecureRandom;

public class ProjectCodeGenerator {

    // No look-alike characters such as 0/O and 1/I
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 6;

    private final ProjectRepository projects;
    private final SecureRandom random = new SecureRandom();

    public ProjectCodeGenerator(ProjectRepository projects) {
        this.projects = projects;
    }

    public String generateUniqueCode() {
        String code;
        do {
            code = randomCode();
        } while (projects.existsByCode(code));
        return code;
    }

    private String randomCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}