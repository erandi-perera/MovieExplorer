package com.example.movieexplorer

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movieexplorer.data.AppDatabase
import com.example.movieexplorer.model.Movie

class AddMoviesActivity : ComponentActivity() {

    private lateinit var db: AppDatabase
    private lateinit var movieDao: com.example.movieexplorer.data.MovieDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get database instance and DAO to insert predefined hardcoded movies
        db = AppDatabase.getDatabase(this)
        movieDao = db.movieDao()

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF121212)
            ) {
                AddMoviesScreen()
            }
        }
    }
    @Composable
    fun AddMoviesScreen(){
        var success by rememberSaveable { mutableStateOf(false) }
        var toastShown by rememberSaveable { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = R.drawable.movies_banner2),
                contentDescription = "Movies Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.7f),
                                Color.Black.copy(alpha = 0.9f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Add Predefined Movies to DB",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                Text(
                    text = "This will add a set of movies from the dataset to your local device.",
                    fontSize = 16.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
            }
        }
        // Prevent showing toast again after screen rotation
        LaunchedEffect(success) {
            if (success && !toastShown) {
                Toast.makeText(
                    this@AddMoviesActivity,
                    "\u2705 Movies added successfully",
                    Toast.LENGTH_SHORT
                ).show()
                toastShown = true
            }
        }

        LaunchedEffect(Unit) {
            val movies = getHardcodedMovies()
            movieDao.insertAll(movies)
            success = true
        }


    }

    private fun getHardcodedMovies(): List<Movie> {
        return listOf(
            Movie(
                imdbID = "tt0111161",
                title = "The Shawshank Redemption",
                year = "1994",
                rated = "R",
                released = "14 Oct 1994",
                runtime = "142 min",
                genre = "Drama",
                director = "Frank Darabont",
                writer = "Stephen King, Frank Darabont",
                actors = "Tim Robbins, Morgan Freeman, Bob Gunton",
                plot = "Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency."
            ),
            Movie(
                imdbID = "tt0068646",
                title = "The Godfather",
                year = "1972",
                rated = "R",
                released = "24 Mar 1972",
                runtime = "175 min",
                genre = "Crime, Drama",
                director = "Francis Ford Coppola",
                writer = "Mario Puzo, Francis Ford Coppola",
                actors = "Marlon Brando, Al Pacino, James Caan",
                plot = "The aging patriarch of an organized crime dynasty transfers control of his clandestine empire to his reluctant son."
            ),
            Movie(
                imdbID = "tt0468569",
                title = "The Dark Knight",
                year = "2008",
                rated = "PG-13",
                released = "18 Jul 2008",
                runtime = "152 min",
                genre = "Action, Crime, Drama",
                director = "Christopher Nolan",
                writer = "Jonathan Nolan, Christopher Nolan",
                actors = "Christian Bale, Heath Ledger, Aaron Eckhart",
                plot = "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests."
            ),
            Movie(
                imdbID = "tt2313197",
                title = "Batman: The Dark Knight Returns, Part 1",
                year = "2012",
                rated = "PG-13",
                released = "25 Sep 2012",
                runtime = "76 min",
                genre = "Animation, Action, Crime, Drama, Thriller",
                director = "Jay Oliva",
                writer = "Bob Kane, Frank Miller, Klaus Janson, Bob Goodman",
                actors = "Peter Weller, Ariel Winter, David Selby, Wade Williams",
                plot = "Batman has not been seen for ten years. A new breed of criminal ravages Gotham City, forcing 55-year-old Bruce Wayne back into the cape and cowl. But, does he still have what it takes to fight crime in a new era?"
            ),
            Movie(
                imdbID = "tt0167260",
                title = "The Lord of the Rings: The Return of the King",
                year = "2003",
                rated = "PG-13",
                released = "17 Dec 2003",
                runtime = "201 min",
                genre = "Action, Adventure, Drama",
                director = "Peter Jackson",
                writer = "J.R.R. Tolkien, Fran Walsh, Philippa Boyens",
                actors = "Elijah Wood, Viggo Mortensen, Ian McKellen",
                plot = "Gandalf and Aragorn lead the World of Men against Sauron's army to draw his gaze from Frodo and Sam as they approach Mount Doom with the One Ring."
            ),
            Movie(
                imdbID = "tt1375666",
                title = "Inception",
                year = "2010",
                rated = "PG-13",
                released = "16 Jul 2010",
                runtime = "148 min",
                genre = "Action, Adventure, Sci-Fi",
                director = "Christopher Nolan",
                writer = "Christopher Nolan",
                actors = "Leonardo DiCaprio, Joseph Gordon-Levitt, Ellen Page",
                plot = "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests."
            ),
            Movie(
                imdbID = "tt0327056",
                title = "Mystic River",
                year = "2003",
                rated = "R",
                released = "15 October 2003",
                runtime = "138 min",
                genre = "Crime, Drama, Mystery",
                director = "Clint Eastwood",
                writer = "Brian Helgeland, Dennis Lehane",
                actors = "Sean Penn, Tim Robbins, Kevin Bacon",
                plot = "The lives of three men who were childhood friends are shattered when one of them suffers a family tragedy."
            ),
            Movie(
                imdbID = "tt0133093",
                title = "The Matrix",
                year = "1999",
                rated = "R",
                released = "31 Mar 1999",
                runtime = "136 min",
                genre = "Action, Sci-Fi",
                director = "Lana Wachowski, Lilly Wachowski",
                writer = "Lilly Wachowski, Lana Wachowski",
                actors = "Keanu Reeves, Laurence Fishburne, Carrie-Anne Moss",
                plot = "When a beautiful stranger leads computer hacker Neo to a forbidding underworld, he discovers the shocking truth--the life he knows is the elaborate deception of an evil cyber-intelligence."
            )
        )
    }
}
