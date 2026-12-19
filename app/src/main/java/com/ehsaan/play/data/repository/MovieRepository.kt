package com.ehsaan.play.data.repository

import android.util.Log
import com.ehsaan.play.core.network.MovieBundleDto
import com.ehsaan.play.data.local.dao.MovieBundleDao
import com.ehsaan.play.data.local.entity.MovieBundle
import com.ehsaan.play.data.local.entity.toDomain
import com.ehsaan.play.data.local.mapper.toDomain
import com.ehsaan.play.data.local.mapper.toEntity
import com.ehsaan.play.core.network.TmdbApi
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import kotlin.math.log

class MovieRepository(
    private val api: TmdbApi,
    private val dao: MovieBundleDao
) {

    suspend fun getWholeMovieData(movieId: Long, forceFetch: Boolean = false): MovieBundle {

        if (!forceFetch) {
            dao.getById(movieId)?.let {
                return it.toDomain()
            }
        }

        val response = api.getWholeMovieData(movieId)
        val body = response.body() ?: throw Exception("Movie not found")

        val domain = body.toDomain()

        dao.insert(domain.toEntity())

        return domain
    }

    suspend fun deleteCachedMovie(id: Long) {
        dao.deleteById(id)
    }
}
