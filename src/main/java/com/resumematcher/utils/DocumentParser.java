package com.resumematcher.utils;

import com.resumematcher.exception.ResumeParsingException;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * Shared document parser for both resumes and job descriptions.
 * Handles PDF, DOCX, DOC, and TXT files via Apache Tika.
 */
@Component
public class DocumentParser {

    private static final Logger log = LoggerFactory.getLogger(DocumentParser.class);

    private static final Set<String> ALLOWED_TYPES = new HashSet<>(Arrays.asList(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/msword",
            "text/plain"
    ));

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    // Tika is stateless and thread-safe; share a single instance.
    private static final Tika tika = new Tika();

    /**
     * Extract raw text from any supported document file.
     *
     * @param file       the uploaded file
     * @param fileLabel  human-readable label for logs/errors (e.g. "resume", "job description")
     * @return extracted plain text
     */
    public String extractText(MultipartFile file, String fileLabel) {
        validateFile(file, fileLabel);
        try (InputStream is = file.getInputStream()) {
            // Use Integer.MAX_VALUE to avoid Tika's default 100 000-character truncation.
            String text = tika.parseToString(is, Integer.MAX_VALUE);
            log.info("Extracted {} characters from {} file: {}",
                    text.length(), fileLabel, file.getOriginalFilename());
            return text;
        } catch (IOException | TikaException e) {
            throw new ResumeParsingException(
                    "Failed to parse " + fileLabel + ": " + file.getOriginalFilename(), e);
        }
    }

    /**
     * Validate file type and size.
     */
    public void validateFile(MultipartFile file, String fileLabel) {
        if (file == null || file.isEmpty()) {
            throw new ResumeParsingException(fileLabel + " file is empty");
        }
        String contentType = file.getContentType();
        if (contentType != null && !ALLOWED_TYPES.contains(contentType)) {
            throw new ResumeParsingException(
                    "Unsupported file type for " + fileLabel + ": " + contentType
                            + ". Allowed: PDF, DOCX, DOC, TXT");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResumeParsingException(
                    fileLabel + " file too large. Maximum size is 10MB");
        }
    }

    /**
     * Extract skills from document text by matching against a known skill set.
     *
     * Pre-lowercases the full text once and pre-lowercases each skill once,
     * then uses a TreeSet to collect results in sorted order without a second pass.
     */
    public List<String> extractSkills(String text, Set<String> knownSkills) {
        String lowerText = text.toLowerCase();

        // Pre-build a map of lowercased skill -> original skill to avoid
        // calling skill.toLowerCase() on every lookup iteration.
        Map<String, String> lowerToOriginal = new HashMap<>((int) (knownSkills.size() / 0.75f) + 1);
        for (String skill : knownSkills) {
            lowerToOriginal.put(skill.toLowerCase(), skill);
        }

        // TreeSet keeps results sorted as they are inserted, avoiding a separate sort pass.
        TreeSet<String> found = new TreeSet<>();
        for (Map.Entry<String, String> entry : lowerToOriginal.entrySet()) {
            if (lowerText.contains(entry.getKey())) {
                found.add(entry.getValue());
            }
        }

        return new ArrayList<>(found);
    }
}
