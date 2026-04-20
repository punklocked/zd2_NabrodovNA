package com.example.zd2_1_nabrodov

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.squareup.picasso.Picasso
import com.example.zd2_1_nabrodov.databinding.ItemMovieBinding
import org.json.JSONObject

const val API_KEY = "3b3ff280"

private val titlesList = listOf(
    "The Witcher",
    "Magicians",
    "Batman",
    "Star Wars",
    "Suicide Squad",
    "Interstellar"
)

class MoviesActivity : AppCompatActivity() {
    private val movieList = mutableListOf<Movie>()
    private lateinit var moviesRecyclerView: RecyclerView
    private lateinit var moviesAdapter: MoviesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movies)

        findViewById<TextView>(R.id.label2).setOnClickListener {
            startActivity(Intent(this@MoviesActivity, MainActivity::class.java))
            finish()
        }

        moviesRecyclerView = findViewById(R.id.moviesRecyclerView)
        moviesAdapter = MoviesAdapter()
        moviesRecyclerView.layoutManager = LinearLayoutManager(this)
        moviesRecyclerView.adapter = moviesAdapter

        loadMovies()
    }

    private fun loadMovies() {
        movieList.clear()
        moviesAdapter.notifyDataSetChanged()
        titlesList.forEach(::requestMovie)
    }

    private fun requestMovie(title: String) {
        val url = "https://www.omdbapi.com/?apikey=$API_KEY&type=movie&s=${Uri.encode(title)}"
        val queue = Volley.newRequestQueue(this)
        val request = StringRequest(
            Request.Method.GET,
            url,
            { result -> parseMovieData(result) },
            { error ->
                Toast.makeText(this, "${getString(R.string.movie_load_error)}: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
        queue.add(request)
    }

    private fun parseMovieData(result: String) {
        val mainObject = JSONObject(result)
        if (!mainObject.has("Search")) {
            if (movieList.isEmpty()) {
                Toast.makeText(this, R.string.empty_movies, Toast.LENGTH_SHORT).show()
            }
            return
        }

        val firstMovie = mainObject.getJSONArray("Search").getJSONObject(0)
        val item = Movie(
            title = firstMovie.getString("Title"),
            image = firstMovie.getString("Poster"),
            favorite = false
        )
        val db = MainDB.getDb(applicationContext)

        Thread {
            item.favorite = db.getDao().movieisFav(item.title)
            runOnUiThread {
                movieList.add(item)
                moviesAdapter.notifyItemInserted(movieList.lastIndex)
            }
        }.start()
    }

    private inner class MoviesAdapter : RecyclerView.Adapter<MoviesAdapter.MovieViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
            val binding = ItemMovieBinding.inflate(layoutInflater, parent, false)
            return MovieViewHolder(binding)
        }

        override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
            holder.bind(movieList[position])
        }

        override fun getItemCount(): Int = movieList.size

        private inner class MovieViewHolder(
            private val binding: ItemMovieBinding
        ) : RecyclerView.ViewHolder(binding.root) {
            fun bind(movie: Movie) {
                binding.movieLabel.text = movie.title
                Picasso.get().load(movie.image).fit().into(binding.movieImage)

                binding.favoriteButton.isEnabled = !movie.favorite
                binding.favoriteButton.setBackgroundResource(
                    if (movie.favorite) R.drawable.heart_clicked else R.drawable.heart
                )

                binding.favoriteButton.setOnClickListener {
                    if (movie.favorite) return@setOnClickListener

                    movie.favorite = true
                    notifyItemChanged(bindingAdapterPosition)

                    Thread {
                        MainDB.getDb(applicationContext).getDao().insertItem(movie)
                    }.start()
                }
            }
        }
    }
}
