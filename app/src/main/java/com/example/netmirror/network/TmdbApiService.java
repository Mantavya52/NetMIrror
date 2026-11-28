package com.example.netmirror.network;

import com.example.netmirror.model.CreditsResponse;
import com.example.netmirror.model.MediaDetail;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.model.PagedResponse;
import com.example.netmirror.model.VideoResponse;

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

    // Detail endpoints
    @GET("movie/{movie_id}")
    Call<MediaDetail> getMovieDetails(@Path("movie_id") int movieId);

    @GET("tv/{tv_id}")
    Call<MediaDetail> getTvDetails(@Path("tv_id") int tvId);

    @GET("movie/{movie_id}/credits")
    Call<CreditsResponse> getMovieCredits(@Path("movie_id") int movieId);

    @GET("tv/{tv_id}/credits")
    Call<CreditsResponse> getTvCredits(@Path("tv_id") int tvId);

    @GET("movie/{movie_id}/videos")
    Call<VideoResponse> getMovieVideos(@Path("movie_id") int movieId);

    @GET("tv/{tv_id}/videos")
    Call<VideoResponse> getTvVideos(@Path("tv_id") int tvId);

    @GET("movie/{movie_id}/similar")
    Call<PagedResponse<MediaItem>> getSimilarMovies(@Path("movie_id") int movieId, @Query("page") int page);

    @GET("tv/{tv_id}/similar")
    Call<PagedResponse<MediaItem>> getSimilarTv(@Path("tv_id") int tvId, @Query("page") int page);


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
