package com.example.movieexplorer

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movieexplorer.data.AppDatabase
import com.example.movieexplorer.model.Movie
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import com.example.movieexplorer.shared.MovieDetails


class SearchMovieActivity : ComponentActivity() {

    private lateinit var db: AppDatabase
    private lateinit var movieDao: com.example.movieexplorer.data.MovieDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = AppDatabase.getDatabase(this)
        movieDao = db.movieDao()

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF121212)
            ) {
                SearchMovieScreen()
            }
        }
    }

    @Composable
    fun SearchMovieScreen() {
        var movieTitle by rememberSaveable { mutableStateOf("") }
        var movieJson by rememberSaveable { mutableStateOf<String?>(null) }
        val movieResult = remember(movieJson) {
            movieJson?.let { parseMovieFromJson(it) }
        }
        var isSaveEnabled by rememberSaveable { mutableStateOf(false) }
        var isRetrieveEnabled by rememberSaveable { mutableStateOf(false) }
        var showToast by rememberSaveable { mutableStateOf("") }
        var saveTrigger by rememberSaveable { mutableStateOf(false) }

        if (saveTrigger && movieResult != null) {
            LaunchedEffect(saveTrigger) {
                movieDao.insertAll(listOf(movieResult))
                showToast = "Movie saved!"
                isSaveEnabled = false
                saveTrigger = false
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Search Movie",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Cursive,
                color = Color.White,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black, offset = Offset(4f, 4f), blurRadius = 8f
                    )
                ),
                modifier = Modifier.padding(bottom = 20.dp)
            )

            OutlinedTextField(
                value = movieTitle,
                onValueChange = {
                    movieTitle = it
                    movieJson = null
                    isSaveEnabled = false
                    isRetrieveEnabled = it.trim().isNotEmpty()
                },
                label = { Text("Enter movie title" , color = Color.Gray) },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                trailingIcon = {
                    if (movieTitle.isNotEmpty()) {
                        IconButton(onClick = {
                            movieTitle = ""
                            movieJson = null
                            isSaveEnabled = false
                            isRetrieveEnabled = false
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear text",
                                tint = Color.Gray
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Gray,
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = Color.Gray,
                    focusedContainerColor = Color(0xFF121212),
                    unfocusedContainerColor = Color(0xFF1E1E1E)
                )
            )

            Button(
                onClick = {
                    fetchMovieDetails(movieTitle) { movie ->
                        movieJson = movie?.let { convertMovieToJson(it) }
                        isSaveEnabled = movie != null
                        isRetrieveEnabled = false
                    }
                },
                enabled = isRetrieveEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFf5c518),
                    contentColor = Color.Black,
                    disabledContainerColor = Color(0xFF333233),
                    disabledContentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Retrieve Movie", fontWeight = FontWeight.Normal)
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            ) {
                movieResult?.let { movie ->
                    item {
                        MovieDetails(movie)
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
                item {
                    Button(
                        onClick = { saveTrigger = true },
                        enabled = isSaveEnabled,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFf5c518),
                            contentColor = Color.Black,
                            disabledContainerColor = Color(0xFF333233),
                            disabledContentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Movie to Database",
                            fontWeight = if (isSaveEnabled) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }

            if (showToast.isNotEmpty()) {
                LaunchedEffect(showToast) {
                    Toast.makeText(this@SearchMovieActivity, showToast, Toast.LENGTH_SHORT).show()
                    showToast = ""
                }
            }

        }
    }

    /**
     * Fetches movie details from OMDb based on title input and calls the provided callback with result.
     */
    private fun fetchMovieDetails(title: String, callback: (Movie?) -> Unit) {
        Thread {
            try {
                val apiKey = "c4c8c487"
                val url = URL("https://www.omdbapi.com/?t=${title.trim()}&apikey=$apiKey")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connect()

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val stream = connection.inputStream.bufferedReader().readText()

                    // to see what the API returned
                    android.util.Log.d("OMDb", "Response JSON: $stream")

                    val json = JSONObject(stream)

                    if (json.getString("Response") == "True") {
                        val movie = Movie(
                            imdbID = json.getString("imdbID"),
                            title = json.getString("Title"),
                            year = json.getString("Year"),
                            rated = json.getString("Rated"),
                            released = json.getString("Released"),
                            runtime = json.getString("Runtime"),
                            genre = json.getString("Genre"),
                            director = json.getString("Director"),
                            writer = json.getString("Writer"),
                            actors = json.getString("Actors"),
                            plot = json.getString("Plot")
                        )
                        runOnUiThread {
                            callback(movie)
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(
                                this@SearchMovieActivity,
                                "\u274C Movie not found in OMDb",
                                Toast.LENGTH_SHORT
                            ).show()
                            callback(null)
                        }
                    }
                } else {
                    runOnUiThread {
                        Toast.makeText(
                            this@SearchMovieActivity,
                            "\u274C API call failed. HTTP code: $responseCode",
                            Toast.LENGTH_SHORT
                        ).show()
                        callback(null)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(
                        this@SearchMovieActivity,
                        "\u274C Network error: ${e.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                    callback(null)
                }
            }
        }.start()
    }
    private fun convertMovieToJson(movie: Movie): String {
        return JSONObject().apply {
            put("imdbID", movie.imdbID)
            put("Title", movie.title)
            put("Year", movie.year)
            put("Rated", movie.rated)
            put("Released", movie.released)
            put("Runtime", movie.runtime)
            put("Genre", movie.genre)
            put("Director", movie.director)
            put("Writer", movie.writer)
            put("Actors", movie.actors)
            put("Plot", movie.plot)
        }.toString()
    }

    private fun parseMovieFromJson(json: String): Movie {
        val obj = JSONObject(json)
        return Movie(
            imdbID = obj.getString("imdbID"),
            title = obj.getString("Title"),
            year = obj.getString("Year"),
            rated = obj.getString("Rated"),
            released = obj.getString("Released"),
            runtime = obj.getString("Runtime"),
            genre = obj.getString("Genre"),
            director = obj.getString("Director"),
            writer = obj.getString("Writer"),
            actors = obj.getString("Actors"),
            plot = obj.getString("Plot")
        )
    }

}
