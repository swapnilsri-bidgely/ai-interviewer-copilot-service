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

    // Approximate upper bound on extracted characters: 10 MB of text is ~10M chars;
    // cap at a generous but bounded limit to avoid unbounded heap allocation.
    private static final int MAX_TEXT_LENGTH = 10 * 1024 * 1024;

    // Static singleton: Tika is thread-safe and expensive to construct.
    private static final Tika TIKA = new Tika();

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
            // Use explicit maxLength to prevent unbounded String allocation.
            String text = TIKA.parseToString(is, MAX_TEXT_LENGTH);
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
     * <p>Pre-lowercases the entire text once and pre-lowercases each skill once,
     * avoiding repeated allocation inside the loop. Results are returned in
     * sorted order via a TreeSet, eliminating a post-sort pass.</p>
     */
    public List<String> extractSkills(String text, Set<String> knownSkills) {
        if (text == null || text.isEmpty() || knownSkills == null || knownSkills.isEmpty()) {
            return Collections.emptyList();
        }

        // Lower-case the document text exactly once.
        final String lower = text.toLowerCase(Locale.ROOT);

        // TreeSet gives us sorted insertion without a separate sort pass.
        Set<String> found = new TreeSet<>();

        for (String skill : knownSkills) {
            // Lower-case each skill once per call; avoids repeated allocation
            // if this method is called in a tight loop with the same skill set
            // consider pre-building a Map<String,String> lowerSkill->originalSkill
            // outside this method, but that requires API change.
            if (lower.contains(skill.toLowerCase(Locale.ROOT))) {
                found.add(skill);
            }
        }

        return new ArrayList<>(found);
    }
}
