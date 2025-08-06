package com.example.movieexplorer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.movieexplorer.model.Movie

@Dao
interface MovieDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(movies: List<Movie>)

    @Query("SELECT * FROM movies")
    suspend fun getAllMovies(): List<Movie>

    // Query to find all movies that contain the given actor name (case-insensitive)
    @Query("SELECT * FROM movies WHERE actors LIKE :actorName")
    suspend fun searchByActor(actorName: String): List<Movie>


}

