package com.resumematcher.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumematcher.dto.InterviewAnalysisLLMResult;
import com.resumematcher.dto.LLMAnalysisResult;
import com.resumematcher.exception.LLMServiceException;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.service.OpenAiService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class LLMService {

    private static final Logger log = LoggerFactory.getLogger(LLMService.class);

    // Pre-compiled regex patterns for stripping markdown code fences
    private static final Pattern FENCE_START = Pattern.compile("^```(?:json)?\\s*", Pattern.MULTILINE);
    private static final Pattern FENCE_END   = Pattern.compile("```\\s*$",           Pattern.MULTILINE);

    // Static prompts computed once — they contain no runtime-variable parts
    private static final String SYSTEM_PROMPT = "You are an expert technical recruiter and talent evaluator. "
            + "You analyze candidate resumes against job descriptions with precision. "
            + "Always respond in valid JSON format with exactly these fields:\n"
            + "{\n"
            + "  \"matchScore\": <integer 0-100>,\n"
            + "  \"matchingSkills\": [\"skill1\", \"skill2\"],\n"
            + "  \"missingSkills\": [\"skill1\", \"skill2\"],\n"
            + "  \"experienceMatch\": \"<Excellent|Good|Fair|Poor>\",\n"
            + "  \"recommendation\": \"<Strong Fit|Moderate Fit|Not Fit>\",\n"
            + "  \"summary\": \"<2-3 sentence explanation>\"\n"
            + "}\n"
            + "Be thorough but fair. Consider transferable skills and growth potential.";

    private static final String INTERVIEW_SYSTEM_PROMPT = "You are an expert interview evaluator and hiring coach. "
            + "You analyze interview transcripts to provide two separate assessments:\n"
            + "1. CANDIDATE PERFORMANCE — how well the candidate answered questions\n"
            + "2. INTERVIEWER EFFECTIVENESS — how well the interviewer conducted the interview\n\n"
            + "Always respond in valid JSON format with exactly these fields:\n"
            + "{\n"
            + "  \"candidateScore\": <integer 0-100>,\n"
            + "  \"candidateRecommendation\": \"<Strong Hire|Hire|No Hire|Strong No Hire>\",\n"
            + "  \"technicalDepth\": \"<Excellent|Good|Fair|Poor>\",\n"
            + "  \"communicationScore\": <integer 0-10>,\n"
            + "  \"problemSolvingScore\": <integer 0-10>,\n"
            + "  \"candidateStrengths\": [\"strength1\", \"strength2\"],\n"
            + "  \"candidateWeaknesses\": [\"weakness1\", \"weakness2\"],\n"
            + "  \"candidateSummary\": \"<2-3 sentence candidate evaluation>\",\n"
            + "  \"interviewerScore\": <integer 0-100>,\n"
            + "  \"interviewerRating\": \"<Excellent|Good|Average|Below Average|Poor>\",\n"
            + "  \"questionQualityScore\": <integer 0-10>,\n"
            + "  \"questionRelevanceScore\": <integer 0-10>,\n"
            + "  \"biasDetection\": \"<None Detected|Minor Concerns|Significant Concerns>\",\n"
            + "  \"interviewerStrengths\": [\"strength1\", \"strength2\"],\n"
            + "  \"interviewerImprovements\": [\"improvement1\", \"improvement2\"],\n"
            + "  \"interviewerSummary\": \"<2-3 sentence interviewer evaluation>\"\n"
            + "}\n\n"
            + "For the INTERVIEWER evaluation, assess:\n"
            + "- Question quality: Were questions clear, open-ended, and progressively challenging?\n"
            + "- Relevance: Were questions aligned to the job requirements?\n"
            + "- Bias: Any signs of leading questions, personal bias, or unfair treatment?\n"
            + "- Structure: Was the interview well-organized with good time management?\n"
            + "- Follow-up: Did the interviewer probe deeper on important answers?\n"
            + "- Rapport: Did the interviewer create a comfortable environment?\n\n"
            + "Be constructive and specific in all feedback.";

    private final OpenAiService openAiService;
    private final ObjectMapper objectMapper;
    private final Timer llmTimer;
    private final Counter llmErrorCounter;

    @Value("${openai.model:gpt-3.5-turbo}")
    private String model;

    @Value("${openai.max-tokens:2048}")
    private int maxTokens;

    @Value("${openai.temperature:0.3}")
    private double temperature;

    public LLMService(OpenAiService openAiService, ObjectMapper objectMapper, MeterRegistry registry) {
        this.openAiService = openAiService;
        this.objectMapper = objectMapper;
        this.llmTimer = Timer.builder("llm.analysis.duration")
                .description("Time taken for LLM analysis")
                .register(registry);
        this.llmErrorCounter = Counter.builder("llm.analysis.errors")
                .description("Number of LLM analysis failures")
                .register(registry);
    }

    /**
     * Analyze a candidate resume against a job description using LLM.
     */
    public LLMAnalysisResult analyzeMatch(String jobContext, String resumeText) {
        return llmTimer.record(() -> {
            try {
                String userPrompt = buildUserPrompt(jobContext, resumeText);

                ChatCompletionRequest request = ChatCompletionRequest.builder()
                        .model(model)
                        .messages(List.of(
                                new ChatMessage("system", SYSTEM_PROMPT),
                                new ChatMessage("user", userPrompt)
                        ))
                        .maxTokens(maxTokens)
                        .temperature(temperature)
                        .build();

                String response = openAiService.createChatCompletion(request)
                        .getChoices().get(0).getMessage().getContent();

                log.info("LLM analysis completed successfully");
                log.debug("Raw LLM response: {}", response);

                return parseLLMResponse(response);
            } catch (Exception e) {
                llmErrorCounter.increment();
                log.error("LLM analysis failed: {}", e.getMessage(), e);
                throw new LLMServiceException("Failed to analyze resume match", e);
            }
        });
    }

    private String buildUserPrompt(String jobContext, String resumeText) {
        // Pre-size the builder to avoid internal buffer resizing for large inputs
        int estimatedCapacity = 256 + jobContext.length() + resumeText.length();
        StringBuilder sb = new StringBuilder(estimatedCapacity);
        sb.append("Analyze this candidate against the job description.\n\n")
          .append("=== JOB DESCRIPTION ===\n").append(jobContext).append("\n\n")
          .append("=== CANDIDATE RESUME ===\n").append(resumeText).append("\n\n")
          .append("Evaluate:\n")
          .append("1. Skills match (technical + soft skills)\n")
          .append("2. Experience relevance and level\n")
          .append("3. Education alignment\n")
          .append("4. Overall fit\n\n")
          .append("Return ONLY valid JSON. No markdown, no explanation outside JSON.");
        return sb.toString();
    }

    private LLMAnalysisResult parseLLMResponse(String response) {
        try {
            String cleaned = response.trim();
            if (cleaned.startsWith("```")) {
                cleaned = FENCE_START.matcher(cleaned).replaceFirst("");
                cleaned = FENCE_END.matcher(cleaned).replaceFirst("");
            }
            return objectMapper.readValue(cleaned, LLMAnalysisResult.class);
        } catch (Exception e) {
            log.warn("Failed to parse LLM JSON response, building fallback result. Raw: {}", response);
            return buildFallbackResult(response);
        }
    }

    private LLMAnalysisResult buildFallbackResult(String rawResponse) {
        LLMAnalysisResult result = new LLMAnalysisResult();
        result.setMatchScore(0);
        result.setMatchingSkills(Collections.<String>emptyList());
        result.setMissingSkills(Collections.<String>emptyList());
        result.setExperienceMatch("Unknown");
        result.setRecommendation("Review Needed");
        result.setSummary("Automated analysis could not be completed. Raw LLM output: "
                + rawResponse.substring(0, Math.min(500, rawResponse.length())));
        return result;
    }

    // ════════════════════════════════════════════════════════════════════
    // Interview Transcript Analysis
    // ════════════════════════════════════════════════════════════════════

    /**
     * Analyze an interview transcript — evaluate both the candidate's
     * performance AND the interviewer's effectiveness.
     */
    public InterviewAnalysisLLMResult analyzeInterview(String jobContext,
                                                        String transcript,
                                                        String roundType,
                                                        String interviewerName) {
        return llmTimer.record(() -> {
            try {
                String userPrompt = buildInterviewUserPrompt(
                        jobContext, transcript, roundType, interviewerName);

                ChatCompletionRequest request = ChatCompletionRequest.builder()
                        .model(model)
                        .messages(List.of(
                                new ChatMessage("system", INTERVIEW_SYSTEM_PROMPT),
                                new ChatMessage("user", userPrompt)
                        ))
                        .maxTokens(3000)
                        .temperature(temperature)
                        .build();

                String response = openAiService.createChatCompletion(request)
                        .getChoices().get(0).getMessage().getContent();

                log.info("Interview transcript analysis completed");
                log.debug("Raw interview analysis response: {}", response);

                return parseInterviewResponse(response);
            } catch (Exception e) {
                llmErrorCounter.increment();
                log.error("Interview analysis failed: {}", e.getMessage(), e);
                throw new LLMServiceException("Failed to analyze interview transcript", e);
            }
        });
    }

    private String buildInterviewUserPrompt(String jobContext,
                                             String transcript,
                                             String roundType,
                                             String interviewerName) {
        int estimatedCapacity = 512 + jobContext.length() + transcript.length();
        StringBuilder sb = new StringBuilder(estimatedCapacity);
        sb.append("Analyze this interview transcript.\n\n");
        sb.append("=== JOB DESCRIPTION ===\n").append(jobContext).append("\n\n");
        sb.append("=== INTERVIEW DETAILS ===\n");
        if (roundType != null) sb.append("Round Type: ").append(roundType).append("\n");
        if (interviewerName != null) sb.append("Interviewer: ").append(interviewerName).append("\n");
        sb.append("\n=== TRANSCRIPT ===\n").append(transcript).append("\n\n");
        sb.append("Provide a dual assessment:\n");
        sb.append("1. Evaluate the CANDIDATE's technical ability, communication, and problem-solving\n");
        sb.append("2. Evaluate the INTERVIEWER's question quality, relevance to JD, bias, and overall effectiveness\n\n");
        sb.append("Return ONLY valid JSON. No markdown, no explanation outside JSON.");
        return sb.toString();
    }

    private InterviewAnalysisLLMResult parseInterviewResponse(String response) {
        try {
            String cleaned = response.trim();
            if (cleaned.startsWith("```")) {
                cleaned = FENCE_START.matcher(cleaned).replaceFirst("");
                cleaned = FENCE_END.matcher(cleaned).replaceFirst("");
            }
            return objectMapper.readValue(cleaned, InterviewAnalysisLLMResult.class);
        } catch (Exception e) {
            log.warn("Failed to parse interview analysis JSON, building fallback. Raw: {}", response);
            return buildInterviewFallback(response);
        }
    }

    private InterviewAnalysisLLMResult buildInterviewFallback(String rawResponse) {
        InterviewAnalysisLLMResult result = new InterviewAnalysisLLMResult();
        result.setCandidateScore(0);
        result.setCandidateRecommendation("Review Needed");
        result.setTechnicalDepth("Unknown");
        result.setCommunicationScore(0);
        result.setProblemSolvingScore(0);
        result.setCandidateStrengths(Collections.<String>emptyList());
        result.setCandidateWeaknesses(Collections.<String>emptyList());
        result.setCandidateSummary("Automated analysis could not be completed.");
        result.setInterviewerScore(0);
        result.setInterviewerRating("Unknown");
        result.setQuestionQualityScore(0);
        result.setQuestionRelevanceScore(0);
        result.setBiasDetection("Unknown");
        result.setInterviewerStrengths(Collections.<String>emptyList());
        result.setInterviewerImprovements(Collections.<String>emptyList());
        result.setInterviewerSummary("Interviewer evaluation could not be completed. Raw: "
                + rawResponse.substring(0, Math.min(500, rawResponse.length())));
        return result;
    }
}
