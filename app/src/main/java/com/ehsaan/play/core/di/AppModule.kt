package com.ehsaan.play.core.di

import com.ehsaan.play.data.local.dao.MovieBundleDao
import com.ehsaan.play.data.local.dao.WatchlistDao
import android.content.Context
import com.ehsaan.play.data.local.WatchMasterDatabase
import com.ehsaan.play.data.repository.MovieRepository
import com.ehsaan.play.data.repository.WatchlistRepository
import com.ehsaan.play.core.network.TmdbApi
import com.ehsaan.play.data.local.dao.CustomListsDao
import com.ehsaan.play.data.local.dao.SeasonDao
import com.ehsaan.play.data.local.dao.TrendingDao
import com.ehsaan.play.data.local.dao.TvBundleDao
import com.ehsaan.play.data.local.dao.TvEpisodeDao
import com.ehsaan.play.data.repository.CustomListsRepository
import com.ehsaan.play.data.repository.PersonRepository
import com.ehsaan.play.data.repository.SearchRepository
import com.ehsaan.play.data.repository.TrendingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton
import com.ehsaan.play.data.repository.TvRepository

@Module
@InstallIn(SingletonComponent::class)
@OptIn(kotlin.uuid.ExperimentalUuidApi::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): WatchMasterDatabase =
        WatchMasterDatabase.getInstance(context)

    @Provides
    fun provideWatchlistDao(db: WatchMasterDatabase) =
        db.watchlistDao()

    @Provides
    fun provideMovieBundleDao(db: WatchMasterDatabase) =
        db.movieBundleDao()

    @Provides
    fun provideTvBundleDao(db: WatchMasterDatabase) =
        db.tvBundleDao()

    @Provides
    fun provideSeasonDao(db: WatchMasterDatabase) =
        db.seasonDao()

    @Provides
    fun provideTvEpisodeDao(db: WatchMasterDatabase) =
        db.tvEpisodeDao()

    @Provides
    fun provideMovieListsDao(db: WatchMasterDatabase) =
        db.movieListsDao()

    @Provides
    fun provideTrendingDao(db: WatchMasterDatabase) =
        db.trendingDao()


    @Provides
    @Singleton
    fun provideTmdbApi(): TmdbApi =
        TmdbApi.create()

    @Provides
    @Singleton
    fun provideMovieRepository(
        api: TmdbApi,
        movieBundleDao: MovieBundleDao
    ): MovieRepository =
        MovieRepository(api, movieBundleDao)

    @Provides
    @Singleton
    fun provideWatchlistRepository(
        watchlistDao: WatchlistDao,
        seasonDao: SeasonDao,
        movieRepository: MovieRepository,
        tvRepository: TvRepository
    ): WatchlistRepository =
        WatchlistRepository(watchlistDao, seasonDao, movieRepository, tvRepository)

    @Provides
    @Singleton
    fun provideSearchRepository(
        api: TmdbApi
    ): SearchRepository =
        SearchRepository(api)

    @Provides
    @Singleton
    fun providerTvRepository(
        api: TmdbApi,
        tvBundleDao: TvBundleDao,
        tvEpisodeDao: TvEpisodeDao,
        seasonDao: SeasonDao
    ): TvRepository = TvRepository(api, tvBundleDao, tvEpisodeDao, seasonDao)

    @Provides
    @Singleton
    fun provideCustomListsRepository(
        movieListsDao: CustomListsDao
    ): CustomListsRepository = CustomListsRepository(movieListsDao)

    @Provides
    @Singleton
    fun providePersonRepository(
        api: TmdbApi
    ): PersonRepository = PersonRepository(api)

    @Provides
    @Singleton
    fun provideTrendingRepository(
        api: TmdbApi,
        dao: TrendingDao
    ): TrendingRepository = TrendingRepository(api, dao)
}