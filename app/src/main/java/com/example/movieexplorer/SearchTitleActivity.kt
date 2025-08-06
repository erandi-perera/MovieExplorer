package com.example.movieexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.movieexplorer.shared.MovieResultCard
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class SearchResultMovie(
    val title: String,
    val year: String,
    val imdbID: String,
    val poster: String
)

class SearchTitleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF121212)
            ) {
                SearchTitleScreen()
            }
        }

    }

    @Composable
    fun SearchTitleScreen() {
        var query by rememberSaveable { mutableStateOf("") }
        var results by rememberSaveable { mutableStateOf(listOf<SearchResultMovie>()) }
        var error by rememberSaveable { mutableStateOf<String?>(null) }

        // Trigger web search automatically
        LaunchedEffect(query) {
            if (query.length >= 3) {

                // Makes HTTP GET request to the OMDb API using the movie title
                // Parses the JSON response into a Movie object
                Thread {
                    try {
                        val apiKey = "c4c8c487"
                        val url = "https://www.omdbapi.com/?s=${query.trim()}&apikey=$apiKey"
                        val connection = URL(url).openConnection() as HttpURLConnection
                        connection.requestMethod = "GET"
                        connection.connect()

                        val responseText = if (connection.responseCode == 200) {
                            connection.inputStream.bufferedReader().readText()
                        } else {
                            connection.errorStream?.bufferedReader()?.readText() ?: "UNKNOWN ERROR"
                        }

                        val json = JSONObject(responseText)

                        if (json.optString("Response") == "True") {
                            val movies = json.getJSONArray("Search")
                            val list = mutableListOf<SearchResultMovie>()
                            for (i in 0 until minOf(10, movies.length())) {
                                val item = movies.getJSONObject(i)
                                list.add(
                                    SearchResultMovie(
                                        title = item.getString("Title"),
                                        year = item.getString("Year"),
                                        imdbID = item.getString("imdbID"),
                                        poster = item.getString("Poster")
                                    )
                                )
                            }

                            runOnUiThread {
                                results = list
                                error = null
                            }
                        } else {
                            runOnUiThread {
                                results = emptyList()
                                error = json.optString("Error", "No results found.")
                            }
                        }
                    } catch (e: Exception) {
                        runOnUiThread {
                            results = emptyList()
                            error = "Error: ${e.message}"
                        }
                    }
                }.start()
            } else {
                results = emptyList()
                error = null
            }
        }



        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Search Movies by Title",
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
                value = query,
                onValueChange = {
                    query = it
                },
                label = { Text("Enter part of a title", color = Color.Gray) },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = {
                            query = ""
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

            Spacer(modifier = Modifier.height(20.dp))

            if (error != null) {
                Text(error ?: "", color = Color.Red)
            }

            LazyColumn {
                items(results) { movie ->
                    MovieResultCard(movie)
                }
            }
        }

    }
}
