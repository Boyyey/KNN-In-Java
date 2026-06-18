package com.recommender.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a user in the recommendation system.
 * Each user is treated as a point in space where coordinates are movie ratings.
 */
public class User {
    private final int userId;
    private final Map<Integer, Double> movieRatings; // movieId -> rating

    public User(int userId) {
        this.userId = userId;
        this.movieRatings = new HashMap<>();
    }

    public void addRating(int movieId, double rating) {
        movieRatings.put(movieId, rating);
    }

    public int getUserId() {
        return userId;
    }

    public Map<Integer, Double> getMovieRatings() {
        return movieRatings;
    }

    public int getRatingCount() {
        return movieRatings.size();
    }

    public double getAverageRating() {
        if (movieRatings.isEmpty()) {
            return 0.0;
        }
        return movieRatings.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", ratingCount=" + movieRatings.size() +
                ", avgRating=" + String.format("%.2f", getAverageRating()) +
                '}';
    }
}
