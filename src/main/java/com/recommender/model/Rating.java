package com.recommender.model;

/**
 * Represents a single rating given by a user to a movie.
 */
public class Rating {
    private final int userId;
    private final int movieId;
    private final double rating;
    private final long timestamp;

    public Rating(int userId, int movieId, double rating, long timestamp) {
        this.userId = userId;
        this.movieId = movieId;
        this.rating = rating;
        this.timestamp = timestamp;
    }

    public Rating(int userId, int movieId, double rating) {
        this(userId, movieId, rating, 0);
    }

    public int getUserId() {
        return userId;
    }

    public int getMovieId() {
        return movieId;
    }

    public double getRating() {
        return rating;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Rating{" +
                "userId=" + userId +
                ", movieId=" + movieId +
                ", rating=" + rating +
                '}';
    }
}
