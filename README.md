# KNN-Based Collaborative Filtering Movie Recommender

A simple yet powerful movie recommendation engine built in Java using K-Nearest Neighbors (KNN) algorithm. This project demonstrates the core concepts behind recommendation systems used by tech giants like Netflix and Amazon.

## The Concept

This recommender treats every user as a point in high-dimensional space, where their coordinates are the ratings they gave to different movies. The KNN algorithm finds users with similar taste patterns and suggests movies those similar users liked that the target user hasn't seen yet.

### Key Features

- **Sparse Vector Handling**: Efficiently handles the sparse nature of movie rating data (users typically rate only a tiny fraction of available movies)
- **Cosine Similarity**: Uses cosine similarity to measure the angle between user rating vectors, providing a robust similarity metric
- **Noise Filtering**: Filters out users with too few ratings to improve recommendation quality
- **K-Nearest Neighbors**: Finds the k most similar users to generate recommendations
- **Weighted Recommendations**: Predicts ratings based on weighted contributions from similar users

## What You'll Learn

By studying this project, you'll understand:

1. **Sparse Vectors**: How to work with high-dimensional data where most dimensions are zero
2. **Cosine Similarity**: A fundamental similarity metric used in recommendation systems
3. **Noise Filtering**: Techniques to improve data quality by removing unreliable users
4. **Collaborative Filtering**: The core algorithm behind many real-world recommendation engines
5. **KNN Algorithm**: A simple yet effective machine learning algorithm for finding similar items

## Project Structure

```
KNN-In-Java/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── recommender/
│                   ├── Main.java                          # Main application entry point
│                   ├── data/
│                   │   └── DatasetLoader.java              # Loads MovieLens dataset
│                   ├── model/
│                   │   ├── User.java                      # User data model
│                   │   ├── Movie.java                     # Movie data model
│                   │   └── Rating.java                    # Rating data model
│                   ├── similarity/
│                   │   └── CosineSimilarity.java          # Cosine similarity calculator
│                   ├── knn/
│                   │   └── KNearestNeighbors.java          # KNN algorithm implementation
│                   └── recommender/
│                       └── Recommender.java                # Recommendation engine
├── data/                                            # Dataset directory (create this)
│   ├── ratings.csv                                 # MovieLens ratings file
│   └── movies.csv                                  # MovieLens movies file
├── LICENSE                                          # MIT License
└── README.md                                       # This file
```

## Getting Started

### Prerequisites

- Java 8 or higher
- MovieLens dataset (download instructions below)

### Download the Dataset

1. Visit the [GroupLens MovieLens website](https://grouplens.org/datasets/movielens/)
2. Download the **small dataset** (`ml-latest-small.zip`) for quick testing
3. Extract the downloaded zip file
4. Create a `data` directory in the project root
5. Copy `ratings.csv` and `movies.csv` to the `data` directory

Your project structure should look like:

```
KNN-In-Java/
├── data/
│   ├── ratings.csv
│   └── movies.csv
└── src/
    └── main/
        └── java/
            └── ...
```

### Compile and Run

```bash
# Compile the project
javac -d bin -sourcepath src/main/java src/main/java/com/recommender/*.java src/main/java/com/recommender/**/*.java

# Run the application
java -cp bin com.recommender.Main
```

Or use your favorite IDE (IntelliJ IDEA, Eclipse, etc.) to open and run the project.

### Using the Application

Once running, you'll see an interactive menu:

1. **Get recommendations for a user**: Enter a user ID to receive personalized movie recommendations
2. **View user's ratings**: See what movies a user has rated
3. **View dataset statistics**: Display information about the loaded dataset
4. **Exit**: Close the application

## How It Works

### 1. Data Loading

The `DatasetLoader` class reads the MovieLens dataset:
- Parses `ratings.csv` to load user-movie ratings
- Parses `movies.csv` to load movie titles and metadata
- Filters out users with fewer than 5 ratings (configurable) to reduce noise

### 2. Cosine Similarity

The `CosineSimilarity` class calculates similarity between users:

```
cos(θ) = (A · B) / (||A|| * ||B||)
```

Where:
- A and B are user rating vectors
- The dot product considers only movies both users have rated
- The magnitude normalizes by the total ratings

### 3. K-Nearest Neighbors

The `KNearestNeighbors` class:
- Calculates similarity between the target user and all other users
- Sorts users by similarity (descending)
- Returns the top-k most similar users

### 4. Recommendation Generation

The `Recommender` class:
- Finds similar users using KNN
- Collects movies rated by similar users that the target user hasn't seen
- Calculates predicted ratings using weighted average:
  ```
  predicted_rating = Σ(similarity * rating) / Σ(similarity)
  ```
- Returns top-N recommendations

## Configuration

You can adjust these parameters in `Main.java`:

- `minRatingsPerUser`: Minimum ratings required for a user to be included (default: 5)
- `k`: Number of nearest neighbors to consider (default: 10)
- `numRecommendations`: Number of recommendations to generate (default: 5)

## Example Output

```
=== KNN-Based Collaborative Filtering Movie Recommender ===

Loading MovieLens dataset...
Filtered users. Remaining: 671
=== Dataset Statistics ===
Total users: 671
Total movies: 9066
Average ratings per user: 149.32
Average ratings per movie: 11.11

--- Menu ---
1. Get recommendations for a user
2. View user's ratings
3. View dataset statistics
4. Exit
Choose an option: 1
Enter user ID: 1

Generating recommendations for user 1...
Found 10 similar users for user 1

=== Recommendations ===
1. Shawshank Redemption, The (1994) (ID: 318)
   Predicted Rating: 4.85/5.0
   Based on 8 similar users

2. Godfather, The (1972) (ID: 858)
   Predicted Rating: 4.72/5.0
   Based on 7 similar users

3. Fight Club (1999) (ID: 2959)
   Predicted Rating: 4.68/5.0
   Based on 6 similar users

4. Pulp Fiction (1994) (ID: 296)
   Predicted Rating: 4.65/5.0
   Based on 9 similar users

5. Forrest Gump (1994) (ID: 356)
   Predicted Rating: 4.61/5.0
   Based on 8 similar users
```

## Mathematical Background

### Cosine Similarity

Cosine similarity measures the cosine of the angle between two vectors:

```
similarity(A, B) = (A · B) / (||A|| × ||B||)
```

For user rating vectors:
- A · B = Σ(rating_A[i] × rating_B[i]) for common movies
- ||A|| = √(Σ(rating_A[i]²))
- ||B|| = √(Σ(rating_B[i]²))

This metric is ideal for sparse vectors because it only considers the overlap between users.

### Weighted Prediction

The predicted rating for a movie is:

```
predicted = Σ(similarity_i × rating_i) / Σ(similarity_i)
```

Where the sum is over all similar users who rated the movie.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Author

**AmirHosseinRasti**

## Acknowledgments

- [GroupLens Research](https://grouplens.org/) for providing the MovieLens dataset
- The collaborative filtering research community for foundational algorithms

## Future Enhancements

Potential improvements for this project:

- Item-based collaborative filtering (find similar movies instead of similar users)
- Matrix factorization (SVD) for better handling of sparse data
- Hybrid approach combining collaborative and content-based filtering
- Evaluation metrics (RMSE, MAE, Precision@K)
- Support for larger datasets
- Caching for performance optimization
- REST API for integration with web applications
