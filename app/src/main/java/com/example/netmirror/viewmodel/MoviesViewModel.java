package com.example.netmirror.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.netmirror.R;
import com.example.netmirror.data.UserPreferencesManager;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.repository.MediaRepository;
import com.example.netmirror.util.NetworkUtils;
import com.example.netmirror.util.PreferenceOptionsProvider;
import com.example.netmirror.util.Resource;

import java.util.List;
import java.util.Set;

public class MoviesViewModel extends AndroidViewModel {
    private final MediaRepository repository = new MediaRepository();
    private final UserPreferencesManager prefsManager;

    private final MutableLiveData<List<MediaItem>> discoverMovies = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> trendingMovies = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> topRatedMovies = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> uiState = new MutableLiveData<>();
    private Integer lastGenreId = null;

    public MoviesViewModel(@NonNull Application application) {
        super(application);
        prefsManager = new UserPreferencesManager(application);
        loadInitialData();
    }

    public void retry() {
        Integer genreToRestore = lastGenreId;
        loadInitialData();
        if (genreToRestore != null) {
            filterByGenre(genreToRestore);
        }
    }

    private void loadInitialData() {
        if (!NetworkUtils.isConnected(getApplication())) {
            uiState.setValue(Resource.error(getApplication().getString(R.string.error_offline)));
            return;
        }
        repository.fetchTrendingMovies(trendingMovies);
        repository.fetchTopRatedMovies(topRatedMovies);
        filterByGenre(null); // null = "All" (uses user's onboarding genres)
    }

    public void filterByGenre(Integer movieGenreId) {
        lastGenreId = movieGenreId;
        if (!NetworkUtils.isConnected(getApplication())) {
            uiState.setValue(Resource.error(getApplication().getString(R.string.error_offline)));
            return;
        }
        uiState.setValue(Resource.loading());
        Set<String> languages = prefsManager.getSelectedLanguages();
        String country = prefsManager.getSelectedCountry();
        String genresQuery = (movieGenreId != null)
                ? String.valueOf(movieGenreId)
                : PreferenceOptionsProvider.buildMovieGenreQuery(prefsManager.getSelectedGenres());

        repository.fetchPersonalizedMovies(languages, genresQuery, country, "popularity.desc", discoverMovies, uiState);
    }

    public LiveData<Resource<Void>> getUiState() { return uiState; }

    public LiveData<List<MediaItem>> getDiscoverMovies() { return discoverMovies; }
    public LiveData<List<MediaItem>> getTrendingMovies() { return trendingMovies; }
    public LiveData<List<MediaItem>> getTopRatedMovies() { return topRatedMovies; }
}