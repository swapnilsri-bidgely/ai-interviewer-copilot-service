package com.resumematcher.service;

import com.resumematcher.dto.DtoMapper;
import com.resumematcher.dto.JobRequest;
import com.resumematcher.dto.JobResponse;
import com.resumematcher.entity.Job;
import com.resumematcher.exception.ResourceNotFoundException;
import com.resumematcher.llm.EmbeddingService;
import com.resumematcher.repository.JobRepository;
import com.resumematcher.utils.DocumentParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class JobService {

    private static final Logger log = LoggerFactory.getLogger(JobService.class);

    private final JobRepository jobRepository;
    private final EmbeddingService embeddingService;
    private final DocumentParser documentParser;

    public JobService(JobRepository jobRepository,
                      EmbeddingService embeddingService,
                      DocumentParser documentParser) {
        this.jobRepository = jobRepository;
        this.embeddingService = embeddingService;
        this.documentParser = documentParser;
    }

    public JobResponse createJob(JobRequest request) {
        Job job = DtoMapper.toEntity(request);

        // Generate and store embedding for the job description
        try {
            List<Double> embedding = embeddingService.generateEmbedding(request.getDescription());
            job.setDescriptionEmbedding(embeddingService.serializeEmbedding(embedding));
            log.info("Generated embedding for job: {}", request.getTitle());
        } catch (Exception e) {
            log.warn("Failed to generate embedding for job '{}', saving without embedding: {}",
                    request.getTitle(), e.getMessage());
        }

        Job saved = jobRepository.save(job);
        log.info("Created job id={} title='{}'", saved.getId(), saved.getTitle());
        return DtoMapper.toJobResponse(saved);
    }

    /**
     * Create a Job from an uploaded file (PDF/DOCX/TXT).
     * Extracts text from the file, uses it as the job description,
     * and auto-extracts skills from the content.
     *
     * @param file        uploaded JD file
     * @param title       job title (required, passed as form param)
     * @param department  optional department
     * @param experienceRequired optional experience level
     * @param location    optional location
     */
    public JobResponse createJobFromFile(MultipartFile file,
                                         String title,
                                         String department,
                                         String experienceRequired,
                                         String location) {
        log.info("Creating job from uploaded file: {}", file.getOriginalFilename());

        // Step 1: Extract text from the uploaded JD file
        String description = documentParser.extractText(file, "job description");

        // Step 2: Auto-extract skills mentioned in the JD
        List<String> extractedSkills = documentParser.extractSkills(description, KNOWN_SKILLS);
        log.info("Auto-extracted {} skills from JD file", extractedSkills.size());

        // Step 3: Build entity
        Job job = new Job();
        job.setTitle(title);
        job.setDepartment(department);
        job.setDescription(description);
        job.setRequiredSkills(extractedSkills);
        job.setExperienceRequired(experienceRequired);
        job.setLocation(location);

        // Step 4: Generate embedding
        try {
            List<Double> embedding = embeddingService.generateEmbedding(description);
            job.setDescriptionEmbedding(embeddingService.serializeEmbedding(embedding));
            log.info("Generated embedding for file-uploaded job: {}", title);
        } catch (Exception e) {
            log.warn("Failed to generate embedding for job '{}': {}", title, e.getMessage());
        }

        Job saved = jobRepository.save(job);
        log.info("Created job from file: id={} title='{}' skills={}", saved.getId(), title, extractedSkills);
        return DtoMapper.toJobResponse(saved);
    }

    /** Common tech skills for auto-extraction from JD files */
    private static final java.util.Set<String> KNOWN_SKILLS = new java.util.HashSet<>(Arrays.asList(
            "java", "python", "javascript", "typescript", "c++", "c#", "go", "rust", "kotlin", "scala",
            "spring boot", "spring", "react", "angular", "vue", "node.js", "django", "flask", "express",
            "aws", "azure", "gcp", "docker", "kubernetes", "terraform", "jenkins", "ci/cd",
            "postgresql", "mysql", "mongodb", "redis", "elasticsearch", "kafka", "rabbitmq",
            "rest", "graphql", "grpc", "microservices", "html", "css", "sql", "nosql",
            "git", "linux", "agile", "scrum", "jira", "machine learning", "deep learning",
            "tensorflow", "pytorch", "nlp", "data science", "spark", "hadoop",
            "spring security", "hibernate", "jpa", "maven", "gradle"
    ));

    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs() {
        List<JobResponse> responses = new ArrayList<>();
        for (Job job : jobRepository.findAll()) {
            responses.add(DtoMapper.toJobResponse(job));
        }
        return responses;
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = findJobOrThrow(id);
        return DtoMapper.toJobResponse(job);
    }

    public JobResponse updateJob(Long id, JobRequest request) {
        Job job = findJobOrThrow(id);
        DtoMapper.updateEntity(job, request);

        // Regenerate embedding if description changed
        try {
            List<Double> embedding = embeddingService.generateEmbedding(request.getDescription());
            job.setDescriptionEmbedding(embeddingService.serializeEmbedding(embedding));
        } catch (Exception e) {
            log.warn("Failed to regenerate embedding for job {}: {}", id, e.getMessage());
        }

        Job saved = jobRepository.save(job);
        log.info("Updated job id={}", id);
        return DtoMapper.toJobResponse(saved);
    }

    public void deleteJob(Long id) {
        Job job = findJobOrThrow(id);
        jobRepository.delete(job);
        log.info("Deleted job id={}", id);
    }

    /** Package-private: used by MatchingService */
    Job findJobOrThrow(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));
    }
}
