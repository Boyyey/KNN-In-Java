package com.recommender.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a movie in the recommendation system.
 */
public class Movie {
    private final int movieId;
    private final String title;
    private final Map<Integer, Double> userRatings; // userId -> rating

    public Movie(int movieId, String title) {
        this.movieId = movieId;
        this.title = title;
        this.userRatings = new HashMap<>();
    }

    public void addRating(int userId, double rating) {
        userRatings.put(userId, rating);
    }

    public int getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public Map<Integer, Double> getUserRatings() {
        return userRatings;
    }

    public double getAverageRating() {
        if (userRatings.isEmpty()) {
            return 0.0;
        }
        return userRatings.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    @Override
    public String toString() {
        return "Movie{" +
                "movieId=" + movieId +
                ", title='" + title + '\'' +
                ", ratings=" + userRatings.size() +
                '}';
    }
}
