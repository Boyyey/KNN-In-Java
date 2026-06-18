package com.recommender;

import com.recommender.data.DatasetLoader;
import com.recommender.model.User;
import com.recommender.recommender.Recommender;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main application for the KNN-based Collaborative Filtering Movie Recommender.
 * 
 * This application demonstrates a simple recommendation engine similar to those used
 * by Netflix or Amazon. It treats each user as a point in space where their coordinates
 * are the ratings they gave to different movies. KNN finds users with matching tastes
 * and suggests movies they liked that the target user hasn't seen yet.
 * 
 * Key concepts demonstrated:
 * - Sparse vectors (users only rate a small fraction of movies)
 * - Cosine similarity for measuring user similarity
 * - Noise filtering (removing users with too few ratings)
 * - K-Nearest Neighbors for finding similar users
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== KNN-Based Collaborative Filtering Movie Recommender ===");
        System.out.println();

        // Configuration
        int minRatingsPerUser = 5;  // Filter users with fewer ratings (noise reduction)
        int k = 10;                 // Number of nearest neighbors to consider
        int numRecommendations = 5; // Number of recommendations to generate

        // Initialize dataset loader with noise filtering
        DatasetLoader loader = new DatasetLoader(minRatingsPerUser);

        try {
            // Load data
            System.out.println("Loading MovieLens dataset...");
            
            // Note: You need to download the MovieLens dataset first
            // Download from: https://grouplens.org/datasets/movielens/
            // Use the small dataset (ml-latest-small.zip) for quick testing
            // Extract and place ratings.csv and movies.csv in the data directory
            
            String ratingsPath = "data/ratings.csv";
            String moviesPath = "data/movies.csv";
            
            // Check if files exist
            java.io.File ratingsFile = new java.io.File(ratingsPath);
            java.io.File moviesFile = new java.io.File(moviesPath);
            
            if (!ratingsFile.exists() || !moviesFile.exists()) {
                System.out.println("ERROR: Dataset files not found!");
                System.out.println();
                System.out.println("Please follow these steps:");
                System.out.println("1. Download the MovieLens dataset from: https://grouplens.org/datasets/movielens/");
                System.out.println("2. Extract the downloaded zip file");
                System.out.println("3. Create a 'data' directory in the project root");
                System.out.println("4. Copy 'ratings.csv' and 'movies.csv' to the data directory");
                System.out.println();
                System.out.println("Expected file structure:");
                System.out.println("KNN-In-Java/");
                System.out.println("  ├── data/");
                System.out.println("  │   ├── ratings.csv");
                System.out.println("  │   └── movies.csv");
                System.out.println("  └── src/");
                System.out.println();
                return;
            }
            
            loader.loadRatings(ratingsPath);
            loader.loadMovies(moviesPath);
            
            loader.printStatistics();
            System.out.println();

            // Get users and movies
            Map<Integer, User> users = loader.getUsers();
            Map<Integer, com.recommender.model.Movie> movies = loader.getMovies();

            // Create recommender
            Recommender recommender = new Recommender(users, movies, k);

            // Interactive mode
            Scanner scanner = new Scanner(System.in);
            
            while (true) {
                System.out.println("\n--- Menu ---");
                System.out.println("1. Get recommendations for a user");
                System.out.println("2. View user's ratings");
                System.out.println("3. View dataset statistics");
                System.out.println("4. Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine();
                
                switch (choice) {
                    case "1":
                        System.out.print("Enter user ID: ");
                        try {
                            int userId = Integer.parseInt(scanner.nextLine());
                            System.out.println("\nGenerating recommendations for user " + userId + "...");
                            
                            List<Recommender.Recommendation> recommendations = 
                                recommender.recommend(userId, numRecommendations);
                            
                            if (recommendations.isEmpty()) {
                                System.out.println("No recommendations available for this user.");
                                System.out.println("This could mean:");
                                System.out.println("- The user doesn't exist in the dataset");
                                System.out.println("- The user has too few ratings");
                                System.out.println("- Not enough similar users were found");
                            } else {
                                System.out.println("\n=== Recommendations ===");
                                for (int i = 0; i < recommendations.size(); i++) {
                                    Recommender.Recommendation rec = recommendations.get(i);
                                    System.out.printf("%d. %s (ID: %d)\n", i + 1, rec.title, rec.movieId);
                                    System.out.printf("   Predicted Rating: %.2f/5.0\n", rec.predictedRating);
                                    System.out.printf("   Based on %d similar users\n\n", rec.neighborCount);
                                }
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid user ID. Please enter a number.");
                        }
                        break;
                        
                    case "2":
                        System.out.print("Enter user ID: ");
                        try {
                            int userId = Integer.parseInt(scanner.nextLine());
                            User user = users.get(userId);
                            
                            if (user == null) {
                                System.out.println("User not found: " + userId);
                            } else {
                                System.out.println("\n=== User " + userId + " Ratings ===");
                                System.out.println("Total ratings: " + user.getRatingCount());
                                System.out.println("Average rating: " + String.format("%.2f", user.getAverageRating()));
                                System.out.println();
                                
                                user.getMovieRatings().entrySet().stream()
                                    .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                                    .limit(10)
                                    .forEach(entry -> {
                                        com.recommender.model.Movie movie = movies.get(entry.getKey());
                                        String title = movie != null ? movie.getTitle() : "Unknown";
                                        System.out.printf("Movie: %s (ID: %d) - Rating: %.1f\n", 
                                            title, entry.getKey(), entry.getValue());
                                    });
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid user ID. Please enter a number.");
                        }
                        break;
                        
                    case "3":
                        loader.printStatistics();
                        break;
                        
                    case "4":
                        System.out.println("Goodbye!");
                        scanner.close();
                        return;
                        
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
