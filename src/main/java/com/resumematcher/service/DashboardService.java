package com.resumematcher.service;

import com.resumematcher.dto.DashboardResponse;
import com.resumematcher.dto.DashboardResponse.InterviewInsights;
import com.resumematcher.dto.DashboardResponse.RecentInterview;
import com.resumematcher.dto.DashboardResponse.RecentJob;
import com.resumematcher.dto.DashboardResponse.RecentUpload;
import com.resumematcher.dto.DashboardResponse.SummaryCards;
import com.resumematcher.dto.DashboardResponse.TopInterviewer;
import com.resumematcher.dto.DashboardResponse.TopMatchedCandidate;
import com.resumematcher.entity.Candidate;
import com.resumematcher.entity.InterviewFeedback;
import com.resumematcher.entity.Interviewer;
import com.resumematcher.entity.Job;
import com.resumematcher.entity.MatchResult;
import com.resumematcher.repository.CandidateRepository;
import com.resumematcher.repository.InterviewFeedbackRepository;
import com.resumematcher.repository.InterviewerRepository;
import com.resumematcher.repository.JobRepository;
import com.resumematcher.repository.MatchResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;
    private final MatchResultRepository matchResultRepository;
    private final InterviewFeedbackRepository feedbackRepository;
    private final InterviewerRepository interviewerRepository;

    public DashboardService(JobRepository jobRepository,
                            CandidateRepository candidateRepository,
                            MatchResultRepository matchResultRepository,
                            InterviewFeedbackRepository feedbackRepository,
                            InterviewerRepository interviewerRepository) {
        this.jobRepository = jobRepository;
        this.candidateRepository = candidateRepository;
        this.matchResultRepository = matchResultRepository;
        this.feedbackRepository = feedbackRepository;
        this.interviewerRepository = interviewerRepository;
    }

    /**
     * Build the full dashboard response with summary cards,
     * top matched candidates, recent uploads, and recent jobs.
     */
    public DashboardResponse getDashboard() {
        log.info("Building dashboard data");

        DashboardResponse dashboard = new DashboardResponse();
        dashboard.setSummary(buildSummaryCards());
        dashboard.setTopMatchedCandidates(buildTopMatchedCandidates(10));
        dashboard.setRecentUploads(buildRecentUploads(10));
        dashboard.setRecentJobs(buildRecentJobs(10));
        dashboard.setInterviewInsights(buildInterviewInsights(5));

        return dashboard;
    }

    // ── Summary Cards ───────────────────────────────────────────────────

    private SummaryCards buildSummaryCards() {
        SummaryCards cards = new SummaryCards();
        cards.setTotalJobs(jobRepository.count());
        cards.setTotalCandidates(candidateRepository.count());
        cards.setTotalMatches(matchResultRepository.count());
        cards.setTotalInterviews(feedbackRepository.count());

        Double avgScore = matchResultRepository.getAverageMatchScore();
        cards.setAverageMatchScore(avgScore != null ? Math.round(avgScore * 10.0) / 10.0 : null);

        return cards;
    }

    // ── Top Matched Candidates (by match score, descending) ─────────────

    private List<TopMatchedCandidate> buildTopMatchedCandidates(int limit) {
        List<MatchResult> topMatches = matchResultRepository
                .findAllByOrderByMatchScoreDesc(PageRequest.of(0, limit));

        List<TopMatchedCandidate> result = new ArrayList<>();
        for (MatchResult m : topMatches) {
            TopMatchedCandidate dto = new TopMatchedCandidate();
            dto.setCandidateId(m.getCandidate().getId());
            dto.setCandidateName(m.getCandidate().getName());
            dto.setCandidateEmail(m.getCandidate().getEmail());
            dto.setJobId(m.getJob().getId());
            dto.setJobTitle(m.getJob().getTitle());
            dto.setMatchScore(m.getMatchScore());
            dto.setRecommendation(m.getRecommendation());
            dto.setMatchedAt(m.getCreatedAt());
            result.add(dto);
        }
        return result;
    }

    // ── Recent Uploads (candidates by createdAt, descending) ────────────

    private List<RecentUpload> buildRecentUploads(int limit) {
        List<Candidate> recentCandidates = candidateRepository
                .findAllByOrderByCreatedAtDesc(PageRequest.of(0, limit));

        List<RecentUpload> result = new ArrayList<>();
        for (Candidate c : recentCandidates) {
            RecentUpload dto = new RecentUpload();
            dto.setCandidateId(c.getId());
            dto.setCandidateName(c.getName());
            dto.setCandidateEmail(c.getEmail());
            dto.setResumeFileName(c.getResumeFileName());
            dto.setUploadedAt(c.getCreatedAt());
            result.add(dto);
        }
        return result;
    }

    // ── Recent Jobs (by createdAt, descending) with candidate count ─────

    private List<RecentJob> buildRecentJobs(int limit) {
        List<Job> recentJobs = jobRepository.findAll(
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt")))
                .getContent();

        List<RecentJob> result = new ArrayList<>();
        for (Job j : recentJobs) {
            RecentJob dto = new RecentJob();
            dto.setJobId(j.getId());
            dto.setTitle(j.getTitle());
            dto.setDepartment(j.getDepartment());
            dto.setLocation(j.getLocation());
            dto.setCandidateCount(matchResultRepository.findByJobIdOrderByMatchScoreDesc(j.getId()).size());
            dto.setCreatedAt(j.getCreatedAt());
            result.add(dto);
        }
        return result;
    }

    // ── Interview Insights ───────────────────────────────────────────────

    private InterviewInsights buildInterviewInsights(int topLimit) {
        InterviewInsights insights = new InterviewInsights();

        List<InterviewFeedback> allFeedbacks = feedbackRepository.findAll();
        insights.setTotalInterviewsConducted(allFeedbacks.size());
        insights.setTotalInterviewers(interviewerRepository.count());

        // Average candidate score
        double candTotal = 0; int candCount = 0;
        double intTotal = 0; int intCount = 0;
        for (InterviewFeedback f : allFeedbacks) {
            if (f.getCandidateScore() != null) { candTotal += f.getCandidateScore(); candCount++; }
            if (f.getInterviewerScore() != null) { intTotal += f.getInterviewerScore(); intCount++; }
        }
        insights.setAvgCandidateScore(candCount > 0 ? Math.round((candTotal / candCount) * 10.0) / 10.0 : null);
        insights.setAvgInterviewerScore(intCount > 0 ? Math.round((intTotal / intCount) * 10.0) / 10.0 : null);

        // Top interviewers by avg score
        List<Interviewer> activeInterviewers = interviewerRepository.findByActiveTrue();
        List<TopInterviewer> topInterviewers = new ArrayList<>();
        for (Interviewer i : activeInterviewers) {
            List<InterviewFeedback> iFeedbacks = feedbackRepository.findByInterviewerName(i.getName());
            if (iFeedbacks.isEmpty()) continue;
            Double avgScore = feedbackRepository.getAverageInterviewerScore(i.getName());
            TopInterviewer ti = new TopInterviewer();
            ti.setName(i.getName());
            ti.setDepartment(i.getDepartment());
            ti.setSpecialization(i.getSpecialization());
            ti.setInterviewCount(iFeedbacks.size());
            ti.setAvgScore(avgScore != null ? Math.round(avgScore * 10.0) / 10.0 : null);
            topInterviewers.add(ti);
        }
        // Sort by avg score desc
        topInterviewers.sort((a, b) -> {
            if (a.getAvgScore() == null && b.getAvgScore() == null) return 0;
            if (a.getAvgScore() == null) return 1;
            if (b.getAvgScore() == null) return -1;
            return Double.compare(b.getAvgScore(), a.getAvgScore());
        });
        insights.setTopInterviewers(topInterviewers.subList(0, Math.min(topLimit, topInterviewers.size())));

        // Recent interviews (last 5)
        List<InterviewFeedback> sorted = new ArrayList<>(allFeedbacks);
        sorted.sort((a, b) -> {
            if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });

        List<RecentInterview> recentInterviews = new ArrayList<>();
        for (int idx = 0; idx < Math.min(topLimit, sorted.size()); idx++) {
            InterviewFeedback f = sorted.get(idx);
            RecentInterview ri = new RecentInterview();
            ri.setId(f.getId());
            ri.setCandidateName(f.getCandidate() != null ? f.getCandidate().getName() : null);
            ri.setJobTitle(f.getJob() != null ? f.getJob().getTitle() : null);
            ri.setRoundName(f.getRoundName());
            ri.setInterviewerName(f.getInterviewerName());
            ri.setCandidateScore(f.getCandidateScore());
            ri.setInterviewerScore(f.getInterviewerScore());
            ri.setCreatedAt(f.getCreatedAt());
            recentInterviews.add(ri);
        }
        insights.setRecentInterviews(recentInterviews);

        return insights;
    }
}
