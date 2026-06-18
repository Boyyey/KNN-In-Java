package com.recommender.recommender;

import com.recommender.knn.KNearestNeighbors;
import com.recommender.model.Movie;
import com.recommender.model.User;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Movie recommendation engine using collaborative filtering with KNN.
 * Finds similar users and recommends movies they liked that the target user hasn't seen.
 */
public class Recommender {
    private final Map<Integer, User> users;
    private final Map<Integer, Movie> movies;
    private final KNearestNeighbors knn;
    private final int minNeighbors;

    public Recommender(Map<Integer, User> users, Map<Integer, Movie> movies, int k) {
        this(users, movies, k, 3);
    }

    public Recommender(Map<Integer, User> users, Map<Integer, Movie> movies, int k, int minNeighbors) {
        this.users = users;
        this.movies = movies;
        this.knn = new KNearestNeighbors(k);
        this.minNeighbors = minNeighbors;
    }

    /**
     * Generate movie recommendations for a target user.
     * 
     * @param targetUserId The user to generate recommendations for
     * @param numRecommendations Number of recommendations to return
     * @return List of recommended movies with predicted ratings
     */
    public List<Recommendation> recommend(int targetUserId, int numRecommendations) {
        User targetUser = users.get(targetUserId);
        if (targetUser == null) {
            System.err.println("User not found: " + targetUserId);
            return Collections.emptyList();
        }

        // Find similar users
        List<KNearestNeighbors.Neighbor> neighbors = knn.findNeighbors(targetUser, users);
        
        if (neighbors.size() < minNeighbors) {
            System.out.println("Not enough similar users found for user " + targetUserId + 
                             " (found: " + neighbors.size() + ", required: " + minNeighbors + ")");
            return Collections.emptyList();
        }

        System.out.println("Found " + neighbors.size() + " similar users for user " + targetUserId);

        // Collect movie recommendations from neighbors
        Map<Integer, MovieRecommendationScore> movieScores = new HashMap<>();

        for (KNearestNeighbors.Neighbor neighbor : neighbors) {
            User neighborUser = neighbor.getUser();
            double similarity = neighbor.getSimilarity();

            for (Map.Entry<Integer, Double> entry : neighborUser.getMovieRatings().entrySet()) {
                int movieId = entry.getKey();
                double rating = entry.getValue();

                // Skip movies the target user has already rated
                if (targetUser.getMovieRatings().containsKey(movieId)) {
                    continue;
                }

                // Weight the rating by similarity
                movieScores.compute(movieId, (id, existing) -> {
                    if (existing == null) {
                        return new MovieRecommendationScore(rating * similarity, similarity, 1);
                    } else {
                        existing.totalScore += rating * similarity;
                        existing.totalSimilarity += similarity;
                        existing.count++;
                        return existing;
                    }
                });
            }
        }

        // Calculate final scores and sort
        List<Recommendation> recommendations = movieScores.entrySet().stream()
                .map(entry -> {
                    int movieId = entry.getKey();
                    MovieRecommendationScore score = entry.getValue();
                    double predictedRating = score.totalScore / score.totalSimilarity;
                    Movie movie = movies.get(movieId);
                    return new Recommendation(
                            movieId,
                            movie != null ? movie.getTitle() : "Unknown",
                            predictedRating,
                            score.count
                    );
                })
                .sorted((a, b) -> Double.compare(b.predictedRating, a.predictedRating))
                .limit(numRecommendations)
                .collect(Collectors.toList());

        return recommendations;
    }

    /**
     * Get recommendations with detailed information about which neighbors contributed.
     */
    public List<DetailedRecommendation> recommendDetailed(int targetUserId, int numRecommendations) {
        User targetUser = users.get(targetUserId);
        if (targetUser == null) {
            return Collections.emptyList();
        }

        List<KNearestNeighbors.Neighbor> neighbors = knn.findNeighbors(targetUser, users);
        
        if (neighbors.size() < minNeighbors) {
            return Collections.emptyList();
        }

        Map<Integer, DetailedMovieScore> movieScores = new HashMap<>();

        for (KNearestNeighbors.Neighbor neighbor : neighbors) {
            User neighborUser = neighbor.getUser();
            double similarity = neighbor.getSimilarity();

            for (Map.Entry<Integer, Double> entry : neighborUser.getMovieRatings().entrySet()) {
                int movieId = entry.getKey();
                double rating = entry.getValue();

                if (targetUser.getMovieRatings().containsKey(movieId)) {
                    continue;
                }

                movieScores.compute(movieId, (id, existing) -> {
                    if (existing == null) {
                        DetailedMovieScore score = new DetailedMovieScore();
                        score.addContribution(neighborUser.getUserId(), rating, similarity);
                        return score;
                    } else {
                        existing.addContribution(neighborUser.getUserId(), rating, similarity);
                        return existing;
                    }
                });
            }
        }

        return movieScores.entrySet().stream()
                .map(entry -> {
                    int movieId = entry.getKey();
                    DetailedMovieScore score = entry.getValue();
                    double predictedRating = score.calculatePredictedRating();
                    Movie movie = movies.get(movieId);
                    return new DetailedRecommendation(
                            movieId,
                            movie != null ? movie.getTitle() : "Unknown",
                            predictedRating,
                            score.contributors
                    );
                })
                .sorted((a, b) -> Double.compare(b.predictedRating, a.predictedRating))
                .limit(numRecommendations)
                .collect(Collectors.toList());
    }

    /**
     * Internal class to track recommendation scores.
     */
    private static class MovieRecommendationScore {
        double totalScore;
        double totalSimilarity;
        int count;

        MovieRecommendationScore(double totalScore, double totalSimilarity, int count) {
            this.totalScore = totalScore;
            this.totalSimilarity = totalSimilarity;
            this.count = count;
        }
    }

    /**
     * Internal class to track detailed recommendation scores with contributor info.
     */
    private static class DetailedMovieScore {
        double weightedSum = 0.0;
        double similaritySum = 0.0;
        List<Contributor> contributors = new ArrayList<>();

        void addContribution(int userId, double rating, double similarity) {
            weightedSum += rating * similarity;
            similaritySum += similarity;
            contributors.add(new Contributor(userId, rating, similarity));
        }

        double calculatePredictedRating() {
            return similaritySum > 0 ? weightedSum / similaritySum : 0.0;
        }
    }

    /**
     * Represents a movie recommendation.
     */
    public static class Recommendation {
        public final int movieId;
        public final String title;
        public final double predictedRating;
        public final int neighborCount;

        public Recommendation(int movieId, String title, double predictedRating, int neighborCount) {
            this.movieId = movieId;
            this.title = title;
            this.predictedRating = predictedRating;
            this.neighborCount = neighborCount;
        }

        @Override
        public String toString() {
            return String.format("Movie: %s (ID: %d) - Predicted Rating: %.2f - Based on %d neighbors",
                    title, movieId, predictedRating, neighborCount);
        }
    }

    /**
     * Detailed recommendation with contributor information.
     */
    public static class DetailedRecommendation {
        public final int movieId;
        public final String title;
        public final double predictedRating;
        public final List<Contributor> contributors;

        public DetailedRecommendation(int movieId, String title, double predictedRating, List<Contributor> contributors) {
            this.movieId = movieId;
            this.title = title;
            this.predictedRating = predictedRating;
            this.contributors = contributors;
        }

        @Override
        public String toString() {
            return String.format("Movie: %s (ID: %d) - Predicted Rating: %.2f - Contributors: %s",
                    title, movieId, predictedRating, contributors);
        }
    }

    /**
     * Information about a user who contributed to a recommendation.
     */
    public static class Contributor {
        public final int userId;
        public final double rating;
        public final double similarity;

        public Contributor(int userId, double rating, double similarity) {
            this.userId = userId;
            this.rating = rating;
            this.similarity = similarity;
        }

        @Override
        public String toString() {
            return String.format("User%d(%.1f, sim=%.2f)", userId, rating, similarity);
        }
    }
}
