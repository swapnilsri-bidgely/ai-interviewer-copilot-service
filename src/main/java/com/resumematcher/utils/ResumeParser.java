package com.resumematcher.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Parses resumes (PDF/DOCX) and extracts structured candidate information.
 * Delegates raw file parsing to {@link DocumentParser}.
 */
@Component
public class ResumeParser {

    private static final Logger log = LoggerFactory.getLogger(ResumeParser.class);

    private final DocumentParser documentParser;

    public ResumeParser(DocumentParser documentParser) {
        this.documentParser = documentParser;
    }

    // ── Common tech skills for keyword extraction ──────────────────────
    // All entries are already lowercase; no need to call toLowerCase() at match time.
    private static final Set<String> KNOWN_SKILLS = new HashSet<>(Arrays.asList(
            "java", "python", "javascript", "typescript", "c++", "c#", "go", "rust", "kotlin", "scala",
            "spring boot", "spring", "react", "angular", "vue", "node.js", "django", "flask", "express",
            "aws", "azure", "gcp", "docker", "kubernetes", "terraform", "jenkins", "ci/cd",
            "postgresql", "mysql", "mongodb", "redis", "elasticsearch", "kafka", "rabbitmq",
            "rest", "graphql", "grpc", "microservices", "html", "css", "sql", "nosql",
            "git", "linux", "agile", "scrum", "jira", "machine learning", "deep learning",
            "tensorflow", "pytorch", "nlp", "data science", "spark", "hadoop",
            "spring security", "hibernate", "jpa", "maven", "gradle"
    ));

    // ── Pre-compiled regex patterns ────────────────────────────────────
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("(?:\\+?\\d{1,3}[-.\\s]?)?\\(?\\d{3}\\)?[-.\\s]?\\d{3}[-.\\s]?\\d{4}");

    // ── Pre-built static section-header lists ──────────────────────────
    private static final List<String> EXPERIENCE_HEADERS =
            Arrays.asList("experience", "work history", "employment", "professional experience");

    private static final List<String> EDUCATION_HEADERS =
            Arrays.asList("education", "academic", "qualifications", "certifications");

    private static final List<String> PROJECTS_HEADERS =
            Arrays.asList("projects", "project experience", "key projects", "personal projects");

    private static final List<String> ALL_SECTION_HEADERS = Arrays.asList(
            "experience", "education", "skills", "projects", "summary",
            "objective", "certifications", "awards", "references",
            "work history", "professional", "technical", "languages"
    );

    /**
     * Extract raw text from an uploaded resume file.
     */
    public String extractText(MultipartFile file) {
        return documentParser.extractText(file, "resume");
    }

    /**
     * Extract candidate name — heuristic: first non-empty line.
     */
    public String extractName(String resumeText) {
        String[] lines = resumeText.split("\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && trimmed.length() < 60 && !trimmed.contains("@")) {
                return trimmed;
            }
        }
        return "Unknown";
    }

    /**
     * Extract email address from resume text.
     */
    public String extractEmail(String resumeText) {
        Matcher matcher = EMAIL_PATTERN.matcher(resumeText);
        return matcher.find() ? matcher.group() : null;
    }

    /**
     * Extract phone number from resume text.
     */
    public String extractPhone(String resumeText) {
        Matcher matcher = PHONE_PATTERN.matcher(resumeText);
        return matcher.find() ? matcher.group() : null;
    }

    /**
     * Extract skills by matching against known skill keywords.
     */
    public List<String> extractSkills(String resumeText) {
        String lower = resumeText.toLowerCase();
        List<String> found = new ArrayList<>();
        // KNOWN_SKILLS entries are already lowercase — no need for skill.toLowerCase()
        for (String skill : KNOWN_SKILLS) {
            if (lower.contains(skill)) {
                found.add(skill);
            }
        }
        Collections.sort(found);
        return found;
    }

    /**
     * Extract experience section from resume text.
     */
    public String extractExperience(String resumeText) {
        return extractSection(resumeText, EXPERIENCE_HEADERS);
    }

    /**
     * Extract education section from resume text.
     */
    public String extractEducation(String resumeText) {
        return extractSection(resumeText, EDUCATION_HEADERS);
    }

    /**
     * Extract projects section from resume text.
     */
    public String extractProjects(String resumeText) {
        return extractSection(resumeText, PROJECTS_HEADERS);
    }

    // ── Internal helpers ───────────────────────────────────────────────

    private String extractSection(String text, List<String> sectionHeaders) {
        String[] lines = text.split("\\n");
        StringBuilder section = new StringBuilder();
        boolean inSection = false;

        for (String line : lines) {
            String lower = line.trim().toLowerCase();

            if (!inSection) {
                for (String header : sectionHeaders) {
                    if (lower.startsWith(header) || lower.equals(header)) {
                        inSection = true;
                        break;
                    }
                }
            } else {
                // Stop at next major section header
                if (isSectionHeader(lower) && !matchesAny(lower, sectionHeaders)) {
                    break;
                }
                section.append(line).append("\n");
            }
        }

        String result = section.toString().trim();
        return result.isEmpty() ? null : result;
    }

    private boolean isSectionHeader(String line) {
        // Uses the pre-built static constant instead of allocating a new list each call
        return matchesAny(line, ALL_SECTION_HEADERS);
    }

    private boolean matchesAny(String line, List<String> headers) {
        for (String h : headers) {
            if (line.startsWith(h)) return true;
        }
        return false;
    }

}
