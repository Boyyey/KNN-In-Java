package com.recommender.knn;

import com.recommender.model.User;
import com.recommender.similarity.CosineSimilarity;

import java.util.*;

/**
 * K-Nearest Neighbors algorithm for finding similar users.
 * Uses cosine similarity to measure distance between users.
 */
public class KNearestNeighbors {
    private final int k;
    private final boolean useSparseSimilarity;

    public KNearestNeighbors(int k) {
        this(k, false);
    }

    public KNearestNeighbors(int k, boolean useSparseSimilarity) {
        this.k = k;
        this.useSparseSimilarity = useSparseSimilarity;
    }

    /**
     * Find the k most similar users to the target user.
     * 
     * @param targetUser The user to find neighbors for
     * @param allUsers Map of all users in the dataset
     * @return List of similar users sorted by similarity (descending)
     */
    public List<Neighbor> findNeighbors(User targetUser, Map<Integer, User> allUsers) {
        List<Neighbor> similarities = new ArrayList<>();

        for (User user : allUsers.values()) {
            // Skip the target user itself
            if (user.getUserId() == targetUser.getUserId()) {
                continue;
            }

            double similarity;
            if (useSparseSimilarity) {
                similarity = CosineSimilarity.calculateSimilaritySparse(targetUser, user);
            } else {
                similarity = CosineSimilarity.calculateSimilarity(targetUser, user);
            }

            // Only include users with some similarity
            if (similarity > 0) {
                similarities.add(new Neighbor(user, similarity));
            }
        }

        // Sort by similarity (descending)
        similarities.sort((a, b) -> Double.compare(b.similarity, a.similarity));

        // Return top k neighbors
        int resultSize = Math.min(k, similarities.size());
        return similarities.subList(0, resultSize);
    }

    /**
     * Represents a neighboring user with their similarity score.
     */
    public static class Neighbor {
        private final User user;
        private final double similarity;

        public Neighbor(User user, double similarity) {
            this.user = user;
            this.similarity = similarity;
        }

        public User getUser() {
            return user;
        }

        public double getSimilarity() {
            return similarity;
        }

        @Override
        public String toString() {
            return "Neighbor{" +
                    "userId=" + user.getUserId() +
                    ", similarity=" + String.format("%.4f", similarity) +
                    '}';
        }
    }
}
