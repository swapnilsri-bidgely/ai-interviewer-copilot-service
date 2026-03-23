package com.resumematcher.controller;

import com.resumematcher.dto.InterviewerRequest;
import com.resumematcher.dto.InterviewerResponse;
import com.resumematcher.security.LoginRequired;
import com.resumematcher.service.InterviewerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/interviewers")
@LoginRequired
public class InterviewerController {

    private static final Logger log = LoggerFactory.getLogger(InterviewerController.class);

    private final InterviewerService interviewerService;

    public InterviewerController(InterviewerService interviewerService) {
        this.interviewerService = interviewerService;
    }

    @PostMapping
    public ResponseEntity<InterviewerResponse> create(@Valid @RequestBody InterviewerRequest request) {
        log.info("POST /api/v1/interviewers - {}", request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewerService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<InterviewerResponse>> getAll() {
        return ResponseEntity.ok(interviewerService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InterviewerResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(interviewerService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InterviewerResponse> update(@PathVariable Long id,
                                                       @Valid @RequestBody InterviewerRequest request) {
        log.info("PUT /api/v1/interviewers/{}", id);
        return ResponseEntity.ok(interviewerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("DELETE /api/v1/interviewers/{}", id);
        interviewerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<InterviewerResponse> toggleActive(@PathVariable Long id) {
        return ResponseEntity.ok(interviewerService.toggleActive(id));
    }
}
