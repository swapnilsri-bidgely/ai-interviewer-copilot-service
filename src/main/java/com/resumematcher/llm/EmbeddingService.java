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

    // Approximate serialized chars per double value (e.g. "-0.0123456789012345," ~ 21 chars)
    private static final int CHARS_PER_ELEMENT = 22;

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
     * Results are cached by the full input text to avoid hash-collision false hits.
     */
    // Key changed from #text.hashCode() to #text to prevent silent cache collisions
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
     * Serialize embedding vector (boxed List) to a comma-separated string for DB storage.
     */
    public String serializeEmbedding(List<Double> embedding) {
        // Pre-size the builder to avoid internal array reallocations
        StringBuilder sb = new StringBuilder(embedding.size() * CHARS_PER_ELEMENT);
        for (int i = 0; i < embedding.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(embedding.get(i).doubleValue());
        }
        return sb.toString();
    }

    /**
     * Serialize embedding vector (primitive array) to a comma-separated string for DB storage.
     * Avoids boxing overhead when the caller already holds a double[].
     */
    public String serializeEmbedding(double[] embedding) {
        StringBuilder sb = new StringBuilder(embedding.length * CHARS_PER_ELEMENT);
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(embedding[i]);
        }
        return sb.toString();
    }

    /**
     * Deserialize embedding from comma-separated string.
     * Uses indexOf-based parsing to avoid String.split() array allocation and
     * per-token trim() String allocations.
     */
    public double[] deserializeEmbedding(String serialized) {
        if (serialized == null || serialized.isEmpty()) {
            return new double[0];
        }

        // Count commas to pre-size the result array and avoid dynamic resizing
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
                // serializer never emits spaces, but guard with a tight slice
                result[idx++] = Double.parseDouble(serialized.substring(start, i));
                start = i + 1;
            }
        }
        return result;
    }
}
