package com.ehsaan.play.data.local.entity

import com.ehsaan.play.data.CreditsDto
import com.ehsaan.play.data.ImagesDto
import com.ehsaan.play.data.MovieListDto
import com.ehsaan.play.data.ReviewsDto
import com.ehsaan.play.data.WatchProvidersDto
import com.ehsaan.play.core.network.MovieBundleDto
import com.ehsaan.play.data.MovieGenre

data class MovieBundle(
    val id: Long,
    val title: String,
    val overview: String,
    val runtime: Int?,
    val poster_path: String?,
    val backdrop_path: String?,
    val genres: List<MovieGenre>,
    val credits: CreditsDto,
    val images: ImagesDto,
    val watchProviders: WatchProvidersDto?,
    val similar: MovieListDto,
    val recommendations: MovieListDto,
    val reviews: ReviewsDto,
    val cachedAt: Long
)

// mapper extension
fun MovieBundleDto.toDomain(): MovieBundle = MovieBundle(
    id = id,
    title = title,
    overview = overview,
    runtime = runtime,
    poster_path = poster_path,
    backdrop_path = backdrop_path,
    genres = genres,
    credits = credits,
    images = images,
    watchProviders = watchProviders,
    similar = similar,
    recommendations = recommendations,
    reviews = reviews,
    cachedAt = System.currentTimeMillis()
)
