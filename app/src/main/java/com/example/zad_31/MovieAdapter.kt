package com.example.zad_31

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

/** Адаптер сетки фильмов. */
class MovieAdapter(
    private val onClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieHolder>() {

    private val items = mutableListOf<Movie>()

    fun submit(newItems: List<Movie>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false)
        return MovieHolder(view)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: MovieHolder, position: Int) {
        holder.bind(items[position])
    }

    inner class MovieHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val poster = itemView.findViewById<ImageView>(R.id.poster)
        private val title = itemView.findViewById<TextView>(R.id.title)
        private val year = itemView.findViewById<TextView>(R.id.year)

        fun bind(movie: Movie) {
            title.text = movie.title
            year.text = movie.year

            if (movie.poster.startsWith("http")) {
                Glide.with(poster)
                    .load(movie.poster)
                    .into(poster)
            } else {
                poster.setImageDrawable(null)
            }

            itemView.setOnClickListener { onClick(movie) }
        }
    }
}
