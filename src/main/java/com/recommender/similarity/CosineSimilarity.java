package com.recommender.similarity;

import com.recommender.model.User;

import java.util.Map;

/**
 * Calculates cosine similarity between two users.
 * Cosine similarity measures the cosine of the angle between two vectors.
 * In this context, each user is represented as a vector of movie ratings.
 * 
 * Formula: cos(θ) = (A · B) / (||A|| * ||B||)
 * where A · B is the dot product and ||A|| is the magnitude of vector A
 */
public class CosineSimilarity {

    /**
     * Calculate cosine similarity between two users.
     * Only considers movies that both users have rated.
     * 
     * @param user1 First user
     * @param user2 Second user
     * @return Cosine similarity score between 0 and 1
     *         Returns 0 if users have no movies in common
     */
    public static double calculateSimilarity(User user1, User user2) {
        Map<Integer, Double> ratings1 = user1.getMovieRatings();
        Map<Integer, Double> ratings2 = user2.getMovieRatings();

        // Find common movies
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (Map.Entry<Integer, Double> entry : ratings1.entrySet()) {
            int movieId = entry.getKey();
            double rating1 = entry.getValue();

            if (ratings2.containsKey(movieId)) {
                double rating2 = ratings2.get(movieId);
                dotProduct += rating1 * rating2;
            }
            norm1 += rating1 * rating1;
        }

        for (double rating2 : ratings2.values()) {
            norm2 += rating2 * rating2;
        }

        // Avoid division by zero
        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * Calculate cosine similarity considering all movies (sparse vector approach).
     * Treats missing ratings as 0.
     * 
     * @param user1 First user
     * @param user2 Second user
     * @return Cosine similarity score between 0 and 1
     */
    public static double calculateSimilaritySparse(User user1, User user2) {
        Map<Integer, Double> ratings1 = user1.getMovieRatings();
        Map<Integer, Double> ratings2 = user2.getMovieRatings();

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        // Calculate dot product and norms
        for (Map.Entry<Integer, Double> entry : ratings1.entrySet()) {
            int movieId = entry.getKey();
            double rating1 = entry.getValue();
            double rating2 = ratings2.getOrDefault(movieId, 0.0);

            dotProduct += rating1 * rating2;
            norm1 += rating1 * rating1;
        }

        for (double rating2 : ratings2.values()) {
            norm2 += rating2 * rating2;
        }

        // Avoid division by zero
        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
