package com.resumematcher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.resumematcher.utils.ResumeParser;

class ResumeParserTest {

    private final ResumeParser parser = null; // = new ResumeParser();

    private static final String SAMPLE_RESUME =
            "John Doe\n"
            + "john.doe@email.com\n"
            + "+1 (555) 123-4567\n\n"
            + "Summary\n"
            + "Senior Java developer with 8 years of experience.\n\n"
            + "Experience\n"
            + "Senior Software Engineer at TechCorp (2020-present)\n"
            + "- Built microservices using Spring Boot and Docker\n"
            + "- Led team of 5 developers\n\n"
            + "Education\n"
            + "BS Computer Science, MIT, 2015\n\n"
            + "Skills\n"
            + "Java, Spring Boot, Docker, Kubernetes, AWS, PostgreSQL, REST, Git\n\n"
            + "Projects\n"
            + "E-commerce Platform - Full stack development using React and Spring Boot\n";

    @Test
    void extractsName() {
        assertEquals("John Doe", parser.extractName(SAMPLE_RESUME));
    }

    @Test
    void extractsEmail() {
        assertEquals("john.doe@email.com", parser.extractEmail(SAMPLE_RESUME));
    }

    @Test
    void extractsPhone() {
        String phone = parser.extractPhone(SAMPLE_RESUME);
        assertNotNull(phone);
        assertTrue(phone.contains("555"));
    }

    @Test
    void extractsSkills() {
        List<String> skills = parser.extractSkills(SAMPLE_RESUME);
        assertTrue(skills.contains("java"));
        assertTrue(skills.contains("spring boot"));
        assertTrue(skills.contains("docker"));
        assertTrue(skills.contains("aws"));
    }

    @Test
    void extractsExperience() {
        String experience = parser.extractExperience(SAMPLE_RESUME);
        assertNotNull(experience);
        assertTrue(experience.contains("TechCorp"));
    }

    @Test
    void extractsEducation() {
        String education = parser.extractEducation(SAMPLE_RESUME);
        assertNotNull(education);
        assertTrue(education.contains("MIT"));
    }

    @Test
    void extractsProjects() {
        String projects = parser.extractProjects(SAMPLE_RESUME);
        assertNotNull(projects);
        assertTrue(projects.contains("E-commerce"));
    }
}
