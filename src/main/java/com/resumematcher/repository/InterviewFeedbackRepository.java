package com.resumematcher.repository;

import com.resumematcher.entity.InterviewFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewFeedbackRepository extends JpaRepository<InterviewFeedback, Long> {

    List<InterviewFeedback> findByJobIdOrderByRoundNumberAsc(Long jobId);

    List<InterviewFeedback> findByCandidateIdOrderByCreatedAtDesc(Long candidateId);

    List<InterviewFeedback> findByJobIdAndCandidateIdOrderByRoundNumberAsc(Long jobId, Long candidateId);

    @Query("SELECT f FROM InterviewFeedback f WHERE f.interviewerName = :name ORDER BY f.createdAt DESC")
    List<InterviewFeedback> findByInterviewerName(@Param("name") String interviewerName);

    @Query("SELECT AVG(f.interviewerScore) FROM InterviewFeedback f WHERE f.interviewerName = :name")
    Double getAverageInterviewerScore(@Param("name") String interviewerName);
}
