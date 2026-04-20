package com.example.zd2_1_nabrodov

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.asLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.example.zd2_1_nabrodov.databinding.ItemMovieBinding

class FavoriteMoviesActivity : AppCompatActivity() {
    private val favoriteMovieList = mutableListOf<Movie>()
    private lateinit var favMoviesRecyclerView: RecyclerView
    private lateinit var favoriteMoviesAdapter: FavoriteMoviesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorite_movies)

        favMoviesRecyclerView = findViewById(R.id.favMoviesRecyclerView)
        favoriteMoviesAdapter = FavoriteMoviesAdapter()
        favMoviesRecyclerView.layoutManager = LinearLayoutManager(this)
        favMoviesRecyclerView.adapter = favoriteMoviesAdapter

        findViewById<TextView>(R.id.label3).setOnClickListener {
            startActivity(Intent(this@FavoriteMoviesActivity, MainActivity::class.java))
            finish()
        }

        val db = MainDB.getDb(applicationContext)
        db.getDao().getAllItems().asLiveData().observe(this) { items ->
            favoriteMovieList.clear()
            favoriteMovieList.addAll(items)
            favoriteMoviesAdapter.notifyDataSetChanged()
        }
    }

    private inner class FavoriteMoviesAdapter :
        RecyclerView.Adapter<FavoriteMoviesAdapter.FavoriteMovieViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteMovieViewHolder {
            val binding = ItemMovieBinding.inflate(layoutInflater, parent, false)
            return FavoriteMovieViewHolder(binding)
        }

        override fun onBindViewHolder(holder: FavoriteMovieViewHolder, position: Int) {
            holder.bind(favoriteMovieList[position])
        }

        override fun getItemCount(): Int = favoriteMovieList.size

        private inner class FavoriteMovieViewHolder(
            private val binding: ItemMovieBinding
        ) : RecyclerView.ViewHolder(binding.root) {
            fun bind(movie: Movie) {
                binding.movieLabel.text = movie.title
                binding.favoriteButton.setBackgroundResource(R.drawable.heart_clicked)
                Picasso.get().load(movie.image).fit().into(binding.movieImage)

                binding.favoriteButton.setOnClickListener {
                    Thread {
                        MainDB.getDb(applicationContext).getDao().delete(movie)
                    }.start()
                    Toast.makeText(this@FavoriteMoviesActivity, R.string.removed_from_favorites, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
