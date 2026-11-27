package com.example.netmirror.network;

import com.example.netmirror.model.MediaItem;
import com.example.netmirror.model.PagedResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbApiService {
    // Trending movies or TV shows ("day" or "week")
    @GET("trending/movie/{time_window}")
    Call<PagedResponse<MediaItem>> getTrendingMovies(@Path("time_window") String timeWindow);
    @GET("trending/tv/{time_window}")
    Call<PagedResponse<MediaItem>> getTrendingTv(@Path("time_window") String timeWindow);
    // Popular & Top-Rated lists
    @GET("movie/popular")
    Call<PagedResponse<MediaItem>> getPopularMovies(@Query("page") int page);

    @GET("movie/popular")
    Call<PagedResponse<MediaItem>> getPopularMovies(
            @Query("region") String region,
            @Query("page") int page
    );

    @GET("tv/popular")
    Call<PagedResponse<MediaItem>> getPopularTv(@Query("page") int page);
    @GET("movie/top_rated")
    Call<PagedResponse<MediaItem>> getTopRatedMovies(@Query("page") int page);
    // Discover by language (e.g., "hi" for Bollywood/Indian, "en" for Hollywood) & genre
    @GET("discover/movie")
    Call<PagedResponse<MediaItem>> discoverMovies(
            @Query("with_original_language") String language,
            @Query("with_genres") String genreId,
            @Query("sort_by") String sortBy,
            @Query("page") int page
    );

    @GET("discover/movie")
    Call<PagedResponse<MediaItem>> discoverMovies(
            @Query("with_original_language") String language,
            @Query("with_genres") String genreId,
            @Query("region") String region,
            @Query("watch_region") String watchRegion,
            @Query("sort_by") String sortBy,
            @Query("page") int page
    );

    @GET("discover/tv")
    Call<PagedResponse<MediaItem>> discoverTvShows(
            @Query("with_original_language") String language,
            @Query("with_genres") String genreId,
            @Query("sort_by") String sortBy,
            @Query("page") int page
    );

    @GET("discover/tv")
    Call<PagedResponse<MediaItem>> discoverTvShows(
            @Query("with_original_language") String language,
            @Query("with_genres") String genreId,
            @Query("watch_region") String watchRegion,
            @Query("sort_by") String sortBy,
            @Query("page") int page
    );
    // Multi-search (movies + TV shows)
    @GET("search/multi")
    Call<PagedResponse<MediaItem>> searchMulti(
            @Query("query") String query,
            @Query("page") int page
    );
}
