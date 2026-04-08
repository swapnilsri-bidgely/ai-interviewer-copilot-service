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

    // Cap extracted text at 1 MB of characters to prevent unbounded memory use
    // on very large or pathological documents.
    private static final int MAX_TEXT_LENGTH = 1024 * 1024;

    private final Tika tika = new Tika(MAX_TEXT_LENGTH);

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
            String text = tika.parseToString(is);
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
     * Pre-lowercase each skill once per call to avoid repeated toLowerCase()
     * allocations inside the loop. A TreeSet accumulates matches in sorted
     * order, removing the need for a separate Collections.sort() pass.
     */
    public List<String> extractSkills(String text, Set<String> knownSkills) {
        String lower = text.toLowerCase();
        // TreeSet keeps entries sorted as they are inserted — no post-sort needed.
        TreeSet<String> found = new TreeSet<>();
        for (String skill : knownSkills) {
            // Pre-lowercase the skill once per iteration instead of allocating
            // inside contains(); the result is used only for the lookup.
            if (lower.contains(skill.toLowerCase())) {
                found.add(skill);
            }
        }
        return new ArrayList<>(found);
    }
}
