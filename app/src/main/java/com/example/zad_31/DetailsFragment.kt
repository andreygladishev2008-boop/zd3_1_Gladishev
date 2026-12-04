package com.example.zad_31

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide

/** Экран с подробной информацией о фильме. */
class DetailsFragment : Fragment(R.layout.fragment_details) {

    private var movie: Movie? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        movie = arguments?.let {
            Movie(
                imdbID = it.getString("id").orEmpty(),
                title = it.getString("title").orEmpty(),
                year = it.getString("year").orEmpty(),
                poster = it.getString("poster").orEmpty()
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val current = movie ?: return

        val back = view.findViewById<TextView>(R.id.back)
        val poster = view.findViewById<ImageView>(R.id.poster)
        val title = view.findViewById<TextView>(R.id.title)
        val meta = view.findViewById<TextView>(R.id.meta)
        val rating = view.findViewById<TextView>(R.id.rating)
        val plot = view.findViewById<TextView>(R.id.plot)
        val detailsStatus = view.findViewById<TextView>(R.id.detailsStatus)

        back.setOnClickListener { parentFragmentManager.popBackStack() }
        title.text = current.title
        meta.text = current.year
        detailsStatus.text = getString(R.string.loading)

        if (current.poster.startsWith("http")) {
            Glide.with(this).load(current.poster).into(poster)
        }

        Thread {
            val details = runCatching { OmdbApi.details(current.imdbID) }.getOrNull()
            activity?.runOnUiThread {
                if (!isAdded || this@DetailsFragment.view == null) return@runOnUiThread

                if (details == null) {
                    detailsStatus.text = getString(R.string.details_error)
                    return@runOnUiThread
                }

                detailsStatus.visibility = View.GONE
                title.text = details.title.ifBlank { current.title }
                meta.text = listOf(details.year, details.genre, details.runtime)
                    .filter { it.isNotBlank() && it != "N/A" }
                    .joinToString(" • ")
                rating.text = if (details.rating.isBlank() || details.rating == "N/A") {
                    ""
                } else {
                    "IMDb: ${details.rating}"
                }
                plot.text = if (details.plot == "N/A") "" else details.plot

                if (details.poster.startsWith("http")) {
                    Glide.with(this).load(details.poster).into(poster)
                }
            }
        }.start()
    }

    companion object {
        fun newInstance(movie: Movie): DetailsFragment {
            val fragment = DetailsFragment()
            fragment.arguments = Bundle().apply {
                putString("id", movie.imdbID)
                putString("title", movie.title)
                putString("year", movie.year)
                putString("poster", movie.poster)
            }
            return fragment
        }
    }
}
