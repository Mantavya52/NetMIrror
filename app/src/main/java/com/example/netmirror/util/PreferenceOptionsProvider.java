package com.example.netmirror.util;

import com.example.netmirror.R;
import com.example.netmirror.model.CountryOption;
import com.example.netmirror.model.GenreOption;
import com.example.netmirror.model.LanguageOption;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Provides the supported onboarding languages, countries, and genres with TMDB mappings.
 */
public final class PreferenceOptionsProvider {

    private PreferenceOptionsProvider() {
    }

    public static List<LanguageOption> getLanguages() {
        return Arrays.asList(
                new LanguageOption("hi", "Hindi", "हिन्दी"),
                new LanguageOption("en", "English", ""),
                new LanguageOption("ta", "Tamil", "தமிழ்"),
                new LanguageOption("te", "Telugu", "తెలుగు"),
                new LanguageOption("ml", "Malayalam", "മലയാളം"),
                new LanguageOption("kn", "Kannada", "ಕನ್ನಡ"),
                new LanguageOption("bn", "Bengali", "বাংলা"),
                new LanguageOption("mr", "Marathi", "मराठी"),
                new LanguageOption("pa", "Punjabi", "ਪੰਜਾਬੀ"),
                new LanguageOption("ko", "Korean", "한국어")
        );
    }

    public static List<CountryOption> getCountries() {
        return Arrays.asList(
                new CountryOption("IN", "India"),
                new CountryOption("US", "United States"),
                new CountryOption("GB", "United Kingdom"),
                new CountryOption("KR", "Korea"),
                new CountryOption("JP", "Japan"),
                new CountryOption("CN", "China"),
                new CountryOption("ES", "Spain"),
                new CountryOption("FR", "France"),
                new CountryOption("DE", "Germany"),
                new CountryOption("IT", "Italy"),
                new CountryOption("BR", "Brazil"),
                new CountryOption("TH", "Thailand"),
                new CountryOption("TR", "Türkiye"),
                new CountryOption("RU", "Russia"),
                new CountryOption("MX", "Mexico"),
                new CountryOption("ID", "Indonesia")
        );
    }

    public static List<GenreOption> getGenres() {
        return Arrays.asList(
                new GenreOption(28, 10759, "Action", R.drawable.ic_genre_action),
                new GenreOption(35, 35, "Comedy", R.drawable.ic_genre_comedy),
                new GenreOption(18, 18, "Drama", R.drawable.ic_genre_drama),
                new GenreOption(53, 9648, "Thriller", R.drawable.ic_genre_thriller),
                new GenreOption(27, 9648, "Horror", R.drawable.ic_genre_horror),
                new GenreOption(878, 10765, "Sci-Fi", R.drawable.ic_genre_scifi),
                new GenreOption(14, 10765, "Fantasy", R.drawable.ic_genre_fantasy),
                new GenreOption(10749, 10749, "Romance", R.drawable.ic_genre_romance),
                new GenreOption(80, 80, "Crime", R.drawable.ic_genre_crime),
                new GenreOption(9648, 9648, "Mystery", R.drawable.ic_genre_mystery),
                new GenreOption(12, 10759, "Adventure", R.drawable.ic_genre_adventure),
                new GenreOption(16, 16, "Animation", R.drawable.ic_genre_animation),
                new GenreOption(99, 99, "Documentary", R.drawable.ic_genre_documentary),
                new GenreOption(10751, 10751, "Family", R.drawable.ic_genre_family)
        );
    }

    /**
     * Converts saved movie genre IDs into a TMDB pipe-separated OR query string for Movies.
     */
    public static String buildMovieGenreQuery(Set<Integer> movieGenreIds) {
        if (movieGenreIds == null || movieGenreIds.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (Integer id : movieGenreIds) {
            if (sb.length() > 0) sb.append("|");
            sb.append(id);
        }
        return sb.toString();
    }

    /**
     * Converts saved movie genre IDs into a TMDB pipe-separated OR query string for TV Shows.
     */
    public static String buildTvGenreQuery(Set<Integer> movieGenreIds) {
        if (movieGenreIds == null || movieGenreIds.isEmpty()) {
            return null;
        }
        Map<Integer, Integer> movieToTvMap = new HashMap<>();
        for (GenreOption option : getGenres()) {
            movieToTvMap.put(option.getMovieGenreId(), option.getTvGenreId());
        }
        Set<Integer> tvIds = new LinkedHashSet<>();
        for (Integer movieId : movieGenreIds) {
            Integer tvId = movieToTvMap.get(movieId);
            tvIds.add(tvId != null ? tvId : movieId);
        }
        StringBuilder sb = new StringBuilder();
        for (Integer id : tvIds) {
            if (sb.length() > 0) sb.append("|");
            sb.append(id);
        }
        return sb.toString();
    }
}
