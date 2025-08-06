package com.example.movieexplorer.shared

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movieexplorer.SearchResultMovie
import com.example.movieexplorer.model.Movie

@Composable
fun MovieDetails(movie: Movie) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E1E1E)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            MovieDetailRow("Title  ", movie.title)
            MovieDetailRow("Year  ", movie.year)
            MovieDetailRow("Rated  ", movie.rated)
            MovieDetailRow("Released  ", movie.released)
            MovieDetailRow("Runtime  ", movie.runtime)
            MovieDetailRow("Genre  ", movie.genre)
            MovieDetailRow("Director  ", movie.director)
            MovieDetailRow("Writer  ", movie.writer)
            MovieDetailRow("Actors  ", movie.actors)
            MovieDetailRow("Plot  ", movie.plot)
        }
    }
}
@Composable
fun MovieDetailRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = value,
                color = Color(0xFF5799ef),
                fontSize = 14.sp,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(
            thickness = 0.6.dp,
            color = Color.Gray.copy(alpha = 0.4f)
        )
        Spacer(modifier = Modifier.height(6.dp))
    }
}


@Composable
fun MovieResultCard(movie: SearchResultMovie) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E1E1E)
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = movie.title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Year: ${movie.year}",
                color = Color.LightGray,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "IMDb ID: ${movie.imdbID}",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}
