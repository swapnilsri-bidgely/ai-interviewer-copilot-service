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
     * Results are cached keyed on the full text to avoid hash-collision cache misses.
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
     */
    public String serializeEmbedding(List<Double> embedding) {
        // Pre-size: each double value is at most ~20 chars + 1 comma separator
        StringBuilder sb = new StringBuilder(embedding.size() * 22);
        for (int i = 0; i < embedding.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(embedding.get(i).doubleValue());
        }
        return sb.toString();
    }

    /**
     * Deserialize embedding from comma-separated string.
     */
    public double[] deserializeEmbedding(String serialized) {
        if (serialized == null || serialized.isEmpty()) {
            return new double[0];
        }
        String[] parts = serialized.split(",");
        double[] result = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Double.parseDouble(parts[i]); // trim() removed: serializer never adds whitespace
        }
        return result;
    }
}
