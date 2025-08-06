package com.example.movieexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.movieexplorer.shared.MovieDetails


class SearchActorActivity : ComponentActivity() {
    private lateinit var db: AppDatabase
    private lateinit var movieDao: com.example.movieexplorer.data.MovieDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get database instance and DAO to get predefined hardcoded movie's details
        db = AppDatabase.getDatabase(this)
        movieDao = db.movieDao()

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF121212)
            ) {
                SearchActorScreen()
            }
        }
    }
    @Composable
    fun SearchActorScreen(){
        var actorName by rememberSaveable { mutableStateOf("") }
        var movieResults by rememberSaveable { mutableStateOf(emptyList<Movie>()) }
        var isSearchEnabled by rememberSaveable { mutableStateOf(false) }
        var triggerSearch by rememberSaveable { mutableStateOf(false) }

        if (triggerSearch) {
            LaunchedEffect(actorName) {
                val result = movieDao.searchByActor("%${actorName.trim()}%")
                movieResults = result
                triggerSearch = false
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Search by Actor",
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
                value = actorName,
                onValueChange = {
                    actorName = it
                    isSearchEnabled = it.trim().isNotEmpty()
                    movieResults = emptyList()
                },
                label = { Text("Enter actor name", color = Color.Gray) },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                trailingIcon = {
                    if (actorName.isNotEmpty()) {
                        IconButton(onClick = {
                            actorName = ""
                            isSearchEnabled = false
                            movieResults = emptyList()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = Color.Gray
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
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
                    triggerSearch = true
                    isSearchEnabled = false
                },
                enabled = isSearchEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFf5c518),
                    contentColor = Color.Black,
                    disabledContainerColor = Color(0xFF333233),
                    disabledContentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text("Search", fontWeight = FontWeight.Normal)
            }

            if (movieResults.isEmpty()) {
                Spacer(modifier = Modifier.height(50.dp))
                Text(
                    text = "No movies found",
                    color = Color.LightGray
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp)
                ) {
                    items(movieResults) { movie ->
                        MovieDetails(movie)
                    }
                }
            }
        }
    }
}
