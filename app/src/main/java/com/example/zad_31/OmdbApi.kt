package com.example.zad_31

import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Краткая информация о фильме из поиска OMDb. */
data class Movie(
    val imdbID: String,
    val title: String,
    val year: String,
    val poster: String
)

/** Подробная информация о фильме. */
data class MovieDetails(
    val title: String,
    val year: String,
    val genre: String,
    val runtime: String,
    val rating: String,
    val plot: String,
    val poster: String
)

/** Запросы к OMDb API (https://www.omdbapi.com). */
object OmdbApi {

    private const val API_KEY = "3e974fca"
    private const val BASE_URL = "https://www.omdbapi.com/"

    fun search(query: String): List<Movie> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val json = getJson("$BASE_URL?apikey=$API_KEY&type=movie&s=$encoded")
        if (json.optString("Response") != "True") return emptyList()

        val search = json.optJSONArray("Search") ?: return emptyList()
        val movies = mutableListOf<Movie>()
        for (i in 0 until search.length()) {
            val item = search.getJSONObject(i)
            movies.add(
                Movie(
                    imdbID = item.optString("imdbID"),
                    title = item.optString("Title"),
                    year = item.optString("Year"),
                    poster = item.optString("Poster")
                )
            )
        }
        return movies
    }

    fun details(imdbID: String): MovieDetails? {
        val json = getJson("$BASE_URL?apikey=$API_KEY&plot=full&i=$imdbID")
        if (json.optString("Response") != "True") return null
        return MovieDetails(
            title = json.optString("Title"),
            year = json.optString("Year"),
            genre = json.optString("Genre"),
            runtime = json.optString("Runtime"),
            rating = json.optString("imdbRating"),
            plot = json.optString("Plot"),
            poster = json.optString("Poster")
        )
    }

    private fun getJson(url: String): JSONObject {
        var lastError: Exception? = null
        repeat(2) {
            try {
                return requestJson(url)
            } catch (e: Exception) {
                lastError = e
                Log.w("OmdbApi", "Повтор запроса после ошибки", e)
            }
        }
        throw lastError ?: IllegalStateException("OMDb request failed")
    }

    private fun requestJson(url: String): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 8000
        connection.readTimeout = 8000
        connection.requestMethod = "GET"
        connection.setRequestProperty("Connection", "close")
        try {
            val text = connection.inputStream.bufferedReader().use { it.readText() }
            return JSONObject(text)
        } finally {
            connection.disconnect()
        }
    }
}
