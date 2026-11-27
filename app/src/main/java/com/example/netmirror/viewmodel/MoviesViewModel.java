package com.example.netmirror.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.netmirror.data.UserPreferencesManager;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.repository.MediaRepository;
import com.example.netmirror.util.PreferenceOptionsProvider;

import java.util.List;
import java.util.Set;

public class MoviesViewModel extends AndroidViewModel {
    private final MediaRepository repository = new MediaRepository();
    private final UserPreferencesManager prefsManager;

    private final MutableLiveData<List<MediaItem>> discoverMovies = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> trendingMovies = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> topRatedMovies = new MutableLiveData<>();

    public MoviesViewModel(@NonNull Application application) {
        super(application);
        prefsManager = new UserPreferencesManager(application);
        loadInitialData();
    }

    private void loadInitialData() {
        repository.fetchTrendingMovies(trendingMovies);
        repository.fetchTopRatedMovies(topRatedMovies);
        filterByGenre(null); // null = "All" (uses user's onboarding genres)
    }

    public void filterByGenre(Integer movieGenreId) {
        Set<String> languages = prefsManager.getSelectedLanguages();
        String country = prefsManager.getSelectedCountry();
        String genresQuery = (movieGenreId != null)
                ? String.valueOf(movieGenreId)
                : PreferenceOptionsProvider.buildMovieGenreQuery(prefsManager.getSelectedGenres());

        repository.fetchPersonalizedMovies(languages, genresQuery, country, "popularity.desc", discoverMovies);
    }

    public LiveData<List<MediaItem>> getDiscoverMovies() { return discoverMovies; }
    public LiveData<List<MediaItem>> getTrendingMovies() { return trendingMovies; }
    public LiveData<List<MediaItem>> getTopRatedMovies() { return topRatedMovies; }
}