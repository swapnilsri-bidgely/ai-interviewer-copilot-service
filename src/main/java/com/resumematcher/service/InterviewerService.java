package com.resumematcher.service;

import com.resumematcher.dto.InterviewerRequest;
import com.resumematcher.dto.InterviewerResponse;
import com.resumematcher.entity.Interviewer;
import com.resumematcher.exception.ResourceNotFoundException;
import com.resumematcher.repository.InterviewFeedbackRepository;
import com.resumematcher.repository.InterviewerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class InterviewerService {

    private static final Logger log = LoggerFactory.getLogger(InterviewerService.class);

    private final InterviewerRepository interviewerRepository;
    private final InterviewFeedbackRepository feedbackRepository;

    public InterviewerService(InterviewerRepository interviewerRepository,
                              InterviewFeedbackRepository feedbackRepository) {
        this.interviewerRepository = interviewerRepository;
        this.feedbackRepository = feedbackRepository;
    }

    public InterviewerResponse create(InterviewerRequest request) {
        if (request.getEmail() != null && interviewerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Interviewer with email already exists: " + request.getEmail());
        }
        Interviewer entity = new Interviewer();
        mapRequestToEntity(request, entity);
        Interviewer saved = interviewerRepository.save(entity);
        log.info("Interviewer created: {} (id={})", saved.getName(), saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InterviewerResponse> getAll() {
        List<InterviewerResponse> result = new ArrayList<>();
        for (Interviewer i : interviewerRepository.findAll()) {
            result.add(toResponseWithStats(i));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public InterviewerResponse getById(Long id) {
        Interviewer entity = interviewerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interviewer", "id", id));
        return toResponseWithStats(entity);
    }

    public InterviewerResponse update(Long id, InterviewerRequest request) {
        Interviewer entity = interviewerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interviewer", "id", id));
        mapRequestToEntity(request, entity);
        Interviewer saved = interviewerRepository.save(entity);
        log.info("Interviewer updated: {} (id={})", saved.getName(), saved.getId());
        return toResponse(saved);
    }

    public void delete(Long id) {
        if (!interviewerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Interviewer", "id", id);
        }
        interviewerRepository.deleteById(id);
        log.info("Interviewer deleted: id={}", id);
    }

    public InterviewerResponse toggleActive(Long id) {
        Interviewer entity = interviewerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interviewer", "id", id));
        entity.setActive(!entity.getActive());
        Interviewer saved = interviewerRepository.save(entity);
        return toResponse(saved);
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private void mapRequestToEntity(InterviewerRequest req, Interviewer entity) {
        entity.setName(req.getName());
        entity.setEmail(req.getEmail());
        entity.setPhone(req.getPhone());
        entity.setDepartment(req.getDepartment());
        entity.setDesignation(req.getDesignation());
        entity.setSpecialization(req.getSpecialization());
    }

    private InterviewerResponse toResponse(Interviewer e) {
        InterviewerResponse r = new InterviewerResponse();
        r.setId(e.getId());
        r.setName(e.getName());
        r.setEmail(e.getEmail());
        r.setPhone(e.getPhone());
        r.setDepartment(e.getDepartment());
        r.setDesignation(e.getDesignation());
        r.setSpecialization(e.getSpecialization());
        r.setActive(e.getActive());
        r.setCreatedAt(e.getCreatedAt());
        r.setUpdatedAt(e.getUpdatedAt());
        return r;
    }

    private InterviewerResponse toResponseWithStats(Interviewer e) {
        InterviewerResponse r = toResponse(e);
        List<?> feedbacks = feedbackRepository.findByInterviewerName(e.getName());
        r.setTotalInterviews((long) feedbacks.size());
        Double avgScore = feedbackRepository.getAverageInterviewerScore(e.getName());
        r.setAverageScore(avgScore != null ? Math.round(avgScore * 10.0) / 10.0 : null);
        return r;
    }
}
