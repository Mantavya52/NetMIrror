package com.example.netmirror.model;

import androidx.annotation.DrawableRes;

/**
 * Represents a selectable genre option with separate TMDB IDs for Movies and TV Shows.
 */
public class GenreOption {
    private final int movieGenreId;
    private final int tvGenreId;
    private final String name;
    @DrawableRes
    private final int iconResId;

    public GenreOption(int movieGenreId, int tvGenreId, String name, @DrawableRes int iconResId) {
        this.movieGenreId = movieGenreId;
        this.tvGenreId = tvGenreId;
        this.name = name;
        this.iconResId = iconResId;
    }

    public int getMovieGenreId() {
        return movieGenreId;
    }

    public int getTvGenreId() {
        return tvGenreId;
    }

    public String getName() {
        return name;
    }

    public int getIconResId() {
        return iconResId;
    }
}
