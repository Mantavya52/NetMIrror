package com.example.netmirror.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Locale;

public class MediaDetail {
    private static final String IMAGE_BASE_W500 = "https://image.tmdb.org/t/p/w500";
    private static final String IMAGE_BASE_W780 = "https://image.tmdb.org/t/p/w780";

    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("name")
    private String name;

    @SerializedName("tagline")
    private String tagline;

    @SerializedName("overview")
    private String overview;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("backdrop_path")
    private String backdropPath;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("first_air_date")
    private String firstAirDate;

    @SerializedName("vote_average")
    private double voteAverage;

    @SerializedName("runtime")
    private int runtime; // Movies (minutes)

    @SerializedName("number_of_seasons")
    private int numberOfSeasons; // TV Shows

    @SerializedName("genres")
    private List<GenreTag> genres;

    public static class GenreTag {
        @SerializedName("id")
        private int id;

        @SerializedName("name")
        private String name;

        public String getName() {
            return name;
        }
    }

    public int getId() { return id; }

    public String getDisplayTitle() {
        return title != null && !title.isEmpty() ? title : (name != null ? name : "Untitled");
    }

    public String getTagline() { return tagline; }

    public String getOverview() { return overview; }

    public String getFullPosterUrl() {
        return posterPath != null ? IMAGE_BASE_W500 + posterPath : null;
    }

    public String getFullBackdropUrl() {
        return backdropPath != null ? IMAGE_BASE_W780 + backdropPath : getFullPosterUrl();
    }

    public String getFormattedRating() {
        return String.format(Locale.US, "%.1f", voteAverage);
    }

    public String getReleaseYear() {
        String date = releaseDate != null && !releaseDate.isEmpty() ? releaseDate : firstAirDate;
        if (date != null && date.length() >= 4) {
            return date.substring(0, 4);
        }
        return "";
    }

    public String getFormattedDurationOrSeasons(boolean isMovie) {
        if (isMovie && runtime > 0) {
            int hrs = runtime / 60;
            int mins = runtime % 60;
            return hrs > 0 ? String.format(Locale.US, "%dh %dm", hrs, mins) : mins + "m";
        } else if (!isMovie && numberOfSeasons > 0) {
            return numberOfSeasons + (numberOfSeasons == 1 ? " Season" : " Seasons");
        }
        return "";
    }

    public String getFormattedGenres() {
        if (genres == null || genres.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < genres.size(); i++) {
            if (i > 0) sb.append(" • ");
            sb.append(genres.get(i).getName());
        }
        return sb.toString();
    }
    public String getPosterPath() { return posterPath; }
    public String getBackdropPath() { return backdropPath; }
    public String getDisplayDate() {
        return releaseDate != null && !releaseDate.isEmpty() ? releaseDate : firstAirDate;
    }
    public double getVoteAverage() { return voteAverage; }
}