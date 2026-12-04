package com.example.zad_31

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Экран канала: меню каналов, поиск и сетка фильмов. */
class ChannelsFragment : Fragment(R.layout.fragment_channels) {

    private data class Channel(val name: String, val query: String)

    private val channels = listOf(
        Channel("Фантастика", "Star Wars"),
        Channel("Боевики", "Mission Impossible"),
        Channel("Комедии", "Hangover"),
        Channel("Ужасы", "Conjuring"),
        Channel("Драмы", "Godfather"),
        Channel("Мультфильмы", "Toy Story")
    )

    private lateinit var adapter: MovieAdapter
    private lateinit var recycler: RecyclerView
    private lateinit var searchInput: EditText
    private lateinit var status: TextView
    private lateinit var channelRow: LinearLayout

    private var currentChannel = channels.first()
    private var allMovies: List<Movie> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recycler = view.findViewById(R.id.recycler)
        searchInput = view.findViewById(R.id.searchInput)
        status = view.findViewById(R.id.status)
        channelRow = view.findViewById(R.id.channelRow)

        adapter = MovieAdapter { movie -> openDetails(movie) }
        recycler.layoutManager = GridLayoutManager(requireContext(), 3)
        recycler.adapter = adapter

        buildChannelMenu()
        selectChannel(channels.first())

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = filterMovies()
        })
    }

    /** Создаём кнопки каналов из списка — меню всегда совпадает с данными. */
    private fun buildChannelMenu() {
        channels.forEach { channel ->
            val button = Button(requireContext()).apply {
                text = channel.name
                isAllCaps = false
                textSize = 14f
                minWidth = 0
                minHeight = 0
                stateListAnimator = null
                setPadding(dp(16), dp(4), dp(16), dp(4))
                tag = channel
                setOnClickListener { selectChannel(channel) }
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = dp(8)
            channelRow.addView(button, params)
        }
    }

    private fun selectChannel(channel: Channel) {
        currentChannel = channel

        for (i in 0 until channelRow.childCount) {
            val button = channelRow.getChildAt(i) as Button
            val selected = button.tag == channel
            button.backgroundTintList = ColorStateList.valueOf(color(if (selected) R.color.teal else R.color.card))
            button.setTextColor(color(if (selected) R.color.bg_dark else R.color.text_primary))
        }

        searchInput.setText("")
        loadChannel(channel)
    }

    private fun loadChannel(channel: Channel) {
        status.text = getString(R.string.loading)
        allMovies = emptyList()
        adapter.submit(emptyList())

        Thread {
            val movies = runCatching { OmdbApi.search(channel.query) }.getOrNull()
            activity?.runOnUiThread {
                if (!isAdded || view == null || currentChannel != channel) return@runOnUiThread

                if (movies.isNullOrEmpty()) {
                    status.text = getString(R.string.load_error)
                } else {
                    allMovies = movies
                    status.text = ""
                    filterMovies()
                }
            }
        }.start()
    }

    /** Поиск по названию среди уже загруженных фильмов канала. */
    private fun filterMovies() {
        val query = searchInput.text.toString().trim()
        val movies = if (query.isEmpty()) {
            allMovies
        } else {
            allMovies.filter { it.title.contains(query, ignoreCase = true) }
        }

        adapter.submit(movies)
        if (query.isNotEmpty() && movies.isEmpty()) {
            status.text = getString(R.string.no_results)
        } else if (allMovies.isNotEmpty()) {
            status.text = ""
        }
    }

    private fun openDetails(movie: Movie) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.container, DetailsFragment.newInstance(movie))
            .addToBackStack(null)
            .commit()
    }

    private fun color(id: Int) = ContextCompat.getColor(requireContext(), id)

    private fun dp(value: Int) = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        resources.displayMetrics
    ).toInt()
}
