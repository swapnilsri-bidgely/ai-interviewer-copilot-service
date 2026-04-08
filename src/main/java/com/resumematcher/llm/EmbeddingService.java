package com.resumematcher.llm;

import com.theokanning.openai.embedding.EmbeddingRequest;
import com.theokanning.openai.embedding.EmbeddingResult;
import com.theokanning.openai.service.OpenAiService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    // Average chars per serialized double value including separator
    private static final int AVG_DOUBLE_SERIALIZED_LEN = 22;

    private final OpenAiService openAiService;
    private final Timer embeddingTimer;

    @Value("${openai.embedding-model:text-embedding-ada-002}")
    private String embeddingModel;

    public EmbeddingService(OpenAiService openAiService, MeterRegistry registry) {
        this.openAiService = openAiService;
        this.embeddingTimer = Timer.builder("embedding.generation.duration")
                .description("Time taken to generate embeddings")
                .register(registry);
    }

    /**
     * Generate an embedding vector for the given text.
     * Results are cached by the full input text to avoid hash collisions.
     */
    @Cacheable(value = "embeddings", key = "#text")
    public List<Double> generateEmbedding(String text) {
        return embeddingTimer.record(() -> {
            try {
                // Truncate to ~8000 tokens (roughly 32000 chars) for ada-002
                String truncated = text.length() > 32000 ? text.substring(0, 32000) : text;

                EmbeddingRequest request = EmbeddingRequest.builder()
                        .model(embeddingModel)
                        .input(Collections.singletonList(truncated))
                        .build();

                EmbeddingResult result = openAiService.createEmbeddings(request);
                List<Double> embedding = result.getData().get(0).getEmbedding();

                log.debug("Generated embedding of dimension {} for text of length {}",
                        embedding.size(), text.length());
                return embedding;
            } catch (Exception e) {
                log.error("Failed to generate embedding: {}", e.getMessage(), e);
                throw new RuntimeException("Embedding generation failed", e);
            }
        });
    }

    /**
     * Serialize embedding vector to a comma-separated string for DB storage.
     * StringBuilder is pre-sized to avoid internal array resizing.
     */
    public String serializeEmbedding(List<Double> embedding) {
        // Pre-size buffer: each double ~20 chars + 1 comma separator
        StringBuilder sb = new StringBuilder(embedding.size() * AVG_DOUBLE_SERIALIZED_LEN);
        for (int i = 0; i < embedding.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(embedding.get(i).doubleValue());
        }
        return sb.toString();
    }

    /**
     * Deserialize embedding from comma-separated string.
     * Uses indexOf-based parsing to avoid regex overhead from String.split
     * and avoids per-element String allocation from trim().
     */
    public double[] deserializeEmbedding(String serialized) {
        if (serialized == null || serialized.isEmpty()) {
            return new double[0];
        }

        // Count commas to pre-size result array and avoid list resizing
        int count = 1;
        for (int i = 0; i < serialized.length(); i++) {
            if (serialized.charAt(i) == ',') count++;
        }

        double[] result = new double[count];
        int idx = 0;
        int start = 0;
        int len = serialized.length();

        for (int i = 0; i <= len; i++) {
            if (i == len || serialized.charAt(i) == ',') {
                // Use substring without trim; embeddings should not have whitespace,
                // but guard defensively with a fast bounds check.
                int s = start;
                int e = i;
                // skip leading spaces
                while (s < e && serialized.charAt(s) == ' ') s++;
                // skip trailing spaces
                while (e > s && serialized.charAt(e - 1) == ' ') e--;
                result[idx++] = Double.parseDouble(serialized.substring(s, e));
                start = i + 1;
            }
        }
        return result;
    }
}
