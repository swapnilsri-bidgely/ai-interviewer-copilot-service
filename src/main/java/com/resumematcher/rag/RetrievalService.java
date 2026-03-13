package com.resumematcher.rag;

import com.resumematcher.entity.Job;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * RAG Retrieval Service.
 * <p>
 * Retrieves the most relevant sections of a job description
 * to provide focused context to the LLM.
 * <p>
 * In a full production system, this would:
 *   1. Chunk job descriptions into semantic blocks
 *   2. Embed each chunk
 *   3. Store in a vector DB
 *   4. Retrieve top-k chunks by similarity to the resume embedding
 * <p>
 * This implementation provides structured context extraction
 * that works without a dedicated vector DB for chunks.
 */
@Service
public class RetrievalService {

    private static final Logger log = LoggerFactory.getLogger(RetrievalService.class);

    /**
     * Build enriched context from a Job entity for LLM analysis.
     * Structures the JD into clearly labeled sections.
     */
    public String buildJobContext(Job job) {
        StringBuilder context = new StringBuilder();

        context.append("Job Title: ").append(job.getTitle()).append("\n");

        if (job.getDepartment() != null) {
            context.append("Department: ").append(job.getDepartment()).append("\n");
        }
        if (job.getLocation() != null) {
            context.append("Location: ").append(job.getLocation()).append("\n");
        }
        if (job.getExperienceRequired() != null) {
            context.append("Experience Required: ").append(job.getExperienceRequired()).append("\n");
        }

        context.append("\nFull Description:\n").append(job.getDescription()).append("\n");

        if (job.getRequiredSkills() != null && !job.getRequiredSkills().isEmpty()) {
            context.append("\nRequired Skills:\n");
            for (String skill : job.getRequiredSkills()) {
                context.append("- ").append(skill).append("\n");
            }
        }

        log.debug("Built job context of {} characters for job {}", context.length(), job.getId());
        return context.toString();
    }

    /**
     * Split text into chunks of approximately the given size.
     * Splits on paragraph boundaries when possible.
     */
    public List<String> chunkText(String text, int chunkSize) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isEmpty()) return chunks;

        String[] paragraphs = text.split("\\n\\n+");
        StringBuilder current = new StringBuilder();

        for (String paragraph : paragraphs) {
            if (current.length() + paragraph.length() > chunkSize && current.length() > 0) {
                chunks.add(current.toString().trim());
                current = new StringBuilder();
            }
            current.append(paragraph).append("\n\n");
        }

        if (current.length() > 0) {
            chunks.add(current.toString().trim());
        }

        return chunks;
    }
}
