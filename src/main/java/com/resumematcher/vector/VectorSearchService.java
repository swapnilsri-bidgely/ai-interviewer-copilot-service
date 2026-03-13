package com.resumematcher.vector;

import com.resumematcher.llm.EmbeddingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Provides cosine similarity search over embedding vectors.
 * <p>
 * In production with pgvector, you'd use native SQL:
 *   SELECT * FROM jobs ORDER BY description_embedding <=> CAST(:query AS vector) LIMIT :k
 * <p>
 * This implementation provides an in-memory fallback that works
 * without pgvector extension, suitable for development and testing.
 */
@Service
public class VectorSearchService {

    private static final Logger log = LoggerFactory.getLogger(VectorSearchService.class);

    private final EmbeddingService embeddingService;

    public VectorSearchService(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    /**
     * Compute cosine similarity between two embedding vectors.
     *
     * @return value between -1 and 1 (1 = identical, 0 = orthogonal)
     */
    public double cosineSimilarity(String embeddingA, String embeddingB) {
        if (embeddingA == null || embeddingB == null
                || embeddingA.isEmpty() || embeddingB.isEmpty()) {
            return 0.0;
        }

        double[] vecA = embeddingService.deserializeEmbedding(embeddingA);
        double[] vecB = embeddingService.deserializeEmbedding(embeddingB);

        return cosineSimilarity(vecA, vecB);
    }

    /**
     * Compute cosine similarity between two double arrays.
     */
    public double cosineSimilarity(double[] vecA, double[] vecB) {
        if (vecA.length != vecB.length || vecA.length == 0) {
            log.warn("Vector dimension mismatch or empty: {} vs {}", vecA.length, vecB.length);
            return 0.0;
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < vecA.length; i++) {
            dotProduct += vecA[i] * vecB[i];
            normA += vecA[i] * vecA[i];
            normB += vecB[i] * vecB[i];
        }

        double denominator = Math.sqrt(normA) * Math.sqrt(normB);
        if (denominator == 0.0) return 0.0;

        return dotProduct / denominator;
    }

    /**
     * Compute cosine similarity from List<Double> vectors.
     */
    public double cosineSimilarity(List<Double> vecA, List<Double> vecB) {
        double[] a = new double[vecA.size()];
        double[] b = new double[vecB.size()];
        for (int i = 0; i < vecA.size(); i++) a[i] = vecA.get(i);
        for (int i = 0; i < vecB.size(); i++) b[i] = vecB.get(i);
        return cosineSimilarity(a, b);
    }
}
