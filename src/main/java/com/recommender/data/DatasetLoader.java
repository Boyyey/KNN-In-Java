package com.recommender.data;

import com.recommender.model.Movie;
import com.recommender.model.User;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads the MovieLens dataset from CSV files.
 * Supports the standard MovieLens format (userId,movieId,rating,timestamp).
 */
public class DatasetLoader {
    private final Map<Integer, User> users;
    private final Map<Integer, Movie> movies;
    private final int minRatingsPerUser;

    public DatasetLoader(int minRatingsPerUser) {
        this.users = new HashMap<>();
        this.movies = new HashMap<>();
        this.minRatingsPerUser = minRatingsPerUser;
    }

    public DatasetLoader() {
        this(5); // Default: filter users with less than 5 ratings
    }

    /**
     * Load ratings from a MovieLens ratings file.
     * Format: userId,movieId,rating,timestamp
     */
    public void loadRatings(String ratingsFilePath) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(ratingsFilePath))) {
            String line;
            // Skip header if present
            line = br.readLine();
            if (line != null && line.startsWith("userId")) {
                // Header line, skip it
            } else if (line != null) {
                // No header, process this line
                processRatingLine(line);
            }

            while ((line = br.readLine()) != null) {
                processRatingLine(line);
            }
        }

        // Filter users with too few ratings (noise filtering)
        filterUsersByRatingCount();
    }

    private void processRatingLine(String line) {
        String[] parts = line.split(",");
        if (parts.length >= 3) {
            try {
                int userId = Integer.parseInt(parts[0].trim());
                int movieId = Integer.parseInt(parts[1].trim());
                double rating = Double.parseDouble(parts[2].trim());

                // Get or create user
                User user = users.computeIfAbsent(userId, User::new);
                user.addRating(movieId, rating);

                // Get or create movie (without title for now)
                Movie movie = movies.computeIfAbsent(movieId, id -> new Movie(id, "Unknown"));
                movie.addRating(userId, rating);

            } catch (NumberFormatException e) {
                System.err.println("Error parsing line: " + line);
            }
        }
    }

    /**
     * Load movie titles from a MovieLens movies file.
     * Format: movieId,title,genres
     */
    public void loadMovies(String moviesFilePath) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(moviesFilePath))) {
            String line;
            // Skip header if present
            line = br.readLine();
            if (line != null && line.startsWith("movieId")) {
                // Header line, skip it
            } else if (line != null) {
                // No header, process this line
                processMovieLine(line);
            }

            while ((line = br.readLine()) != null) {
                processMovieLine(line);
            }
        }
    }

    private void processMovieLine(String line) {
        // Format: movieId,title,genres
        // Title may contain commas, so we need to handle that
        int firstComma = line.indexOf(',');
        if (firstComma == -1) return;

        try {
            int movieId = Integer.parseInt(line.substring(0, firstComma).trim());
            String rawTitle = line.substring(firstComma + 1);
            
            // Remove genres part if present (after last comma)
            String title = extractTitle(rawTitle);

            // Update or create movie with title
            movies.compute(movieId, (id, existingMovie) -> {
                if (existingMovie == null) {
                    return new Movie(id, title);
                } else {
                    // Movie already exists from ratings, just update title
                    return new Movie(id, title);
                }
            });

        } catch (NumberFormatException e) {
            System.err.println("Error parsing movie line: " + line);
        }
    }

    private String extractTitle(String rawTitle) {
        // Remove genres part if present (after last comma)
        int lastComma = rawTitle.lastIndexOf(',');
        if (lastComma != -1) {
            // Check if it's genres (usually starts with a genre name)
            String afterComma = rawTitle.substring(lastComma + 1).trim();
            if (afterComma.matches("[a-zA-Z\\|]+")) {
                return rawTitle.substring(0, lastComma);
            }
        }
        return rawTitle;
    }

    /**
     * Filter out users with too few ratings to reduce noise.
     */
    private void filterUsersByRatingCount() {
        users.entrySet().removeIf(entry -> entry.getValue().getRatingCount() < minRatingsPerUser);
        System.out.println("Filtered users. Remaining: " + users.size());
    }

    public Map<Integer, User> getUsers() {
        return users;
    }

    public Map<Integer, Movie> getMovies() {
        return movies;
    }

    public void printStatistics() {
        System.out.println("=== Dataset Statistics ===");
        System.out.println("Total users: " + users.size());
        System.out.println("Total movies: " + movies.size());
        
        double avgRatingsPerUser = users.values().stream()
                .mapToInt(User::getRatingCount)
                .average()
                .orElse(0.0);
        System.out.println("Average ratings per user: " + String.format("%.2f", avgRatingsPerUser));
        
        double avgRatingsPerMovie = movies.values().stream()
                .mapToInt(m -> m.getUserRatings().size())
                .average()
                .orElse(0.0);
        System.out.println("Average ratings per movie: " + String.format("%.2f", avgRatingsPerMovie));
    }
}
