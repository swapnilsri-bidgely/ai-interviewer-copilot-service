package com.resumematcher.service;

import com.resumematcher.entity.Candidate;
import com.resumematcher.llm.EmbeddingService;
import com.resumematcher.repository.CandidateRepository;
import com.resumematcher.utils.ResumeParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Handles resume upload, parsing, and candidate profile creation.
 */
@Service
@Transactional
public class ResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeService.class);

    private final CandidateRepository candidateRepository;
    private final ResumeParser resumeParser;
    private final EmbeddingService embeddingService;

    public ResumeService(CandidateRepository candidateRepository,
                         ResumeParser resumeParser,
                         EmbeddingService embeddingService) {
        this.candidateRepository = candidateRepository;
        this.resumeParser = resumeParser;
        this.embeddingService = embeddingService;
    }

    /**
     * Process an uploaded resume: parse text, extract structured info,
     * generate embedding, and save candidate profile.
     */
    public Candidate processResume(MultipartFile file) {
        log.info("Processing resume: {}", file.getOriginalFilename());

        // Step 1: Extract raw text
        String resumeText = resumeParser.extractText(file);

        // Step 2: Extract structured information
        String name = resumeParser.extractName(resumeText);
        String email = resumeParser.extractEmail(resumeText);
        String phone = resumeParser.extractPhone(resumeText);
        List<String> skills = resumeParser.extractSkills(resumeText);
        String experience = resumeParser.extractExperience(resumeText);
        String education = resumeParser.extractEducation(resumeText);
        String projects = resumeParser.extractProjects(resumeText);

        // Step 3: Check if candidate already exists (by email)
        Candidate candidate;
        if (email != null) {
            candidate = candidateRepository.findByEmail(email).orElse(new Candidate());
        } else {
            candidate = new Candidate();
        }

        // Step 4: Populate candidate
        candidate.setName(name);
        candidate.setEmail(email);
        candidate.setPhone(phone);
        candidate.setResumeText(resumeText);
        candidate.setResumeFileName(file.getOriginalFilename());
        candidate.setParsedSkills(skills);
        candidate.setParsedExperience(experience);
        candidate.setParsedEducation(education);
        candidate.setParsedProjects(projects);

        // Step 5: Generate embedding
        try {
            List<Double> embedding = embeddingService.generateEmbedding(resumeText);
            candidate.setResumeEmbedding(embeddingService.serializeEmbedding(embedding));
            log.info("Generated resume embedding for candidate: {}", name);
        } catch (Exception e) {
            log.warn("Failed to generate resume embedding for '{}': {}", name, e.getMessage());
        }

        // Step 6: Save
        Candidate saved = candidateRepository.save(candidate);
        log.info("Saved candidate id={} name='{}' skills={}", saved.getId(), saved.getName(), skills.size());
        return saved;
    }
}
