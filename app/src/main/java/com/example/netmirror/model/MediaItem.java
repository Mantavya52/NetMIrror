package com.example.netmirror.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Represents a single Movie or TV Show returned by TMDB list/search endpoints.
 */
public class MediaItem {

    private static final String IMAGE_BASE_W500 = "https://image.tmdb.org/t/p/w500";
    private static final String IMAGE_BASE_W780 = "https://image.tmdb.org/t/p/w780";

    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title; // Used by Movies

    @SerializedName("name")
    private String name; // Used by TV Shows

    @SerializedName("overview")
    private String overview;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("backdrop_path")
    private String backdropPath;

    @SerializedName("release_date")
    private String releaseDate; // Used by Movies

    @SerializedName("first_air_date")
    private String firstAirDate; // Used by TV Shows

    @SerializedName("vote_average")
    private double voteAverage;

    @SerializedName("media_type")
    private String mediaType; // "movie" or "tv" (present in trending & multi-search)

    @SerializedName("genre_ids")
    private List<Integer> genreIds;

    // --- Clean Helper Getters ---

    public int getId() {
        return id;
    }

    /** Returns movie title or TV show name seamlessly. */
    public String getDisplayTitle() {
        return title != null && !title.isEmpty() ? title : (name != null ? name : "Untitled");
    }

    /** Returns release date (movie) or first air date (TV). */
    public String getDisplayDate() {
        return releaseDate != null && !releaseDate.isEmpty() ? releaseDate : firstAirDate;
    }

    public String getOverview() {
        return overview;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public String getFullPosterUrl() {
        return posterPath != null ? IMAGE_BASE_W500 + posterPath : null;
    }

    public String getFullBackdropUrl() {
        return backdropPath != null ? IMAGE_BASE_W780 + backdropPath : getFullPosterUrl();
    }

    public double getVoteAverage() {
        return voteAverage;
    }

    public String getFormattedRating() {
        return String.format(java.util.Locale.US, "%.1f", voteAverage);
    }

    public String getMediaType() {
        if (mediaType != null) return mediaType;
        return title != null ? "movie" : "tv";
    }

    public List<Integer> getGenreIds() {
        return genreIds;
    }

    public static MediaItem fromWatchlist(int id, String mediaType, String title,
                                          String posterPath, String backdropPath,
                                          String releaseDate, double voteAverage) {
        MediaItem item = new MediaItem();
        item.id = id;
        item.mediaType = mediaType;
        if ("tv".equals(mediaType)) {
            item.name = title;
            item.firstAirDate = releaseDate;
        } else {
            item.title = title;
            item.releaseDate = releaseDate;
        }
        item.posterPath = posterPath;
        item.backdropPath = backdropPath;
        item.voteAverage = voteAverage;
        return item;
    }
}