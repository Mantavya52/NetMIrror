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

public class TvShowsViewModel extends AndroidViewModel {
    private final MediaRepository repository = new MediaRepository();
    private final UserPreferencesManager prefsManager;

    private final MutableLiveData<List<MediaItem>> discoverTv = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> trendingTv = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> popularTv = new MutableLiveData<>();

    public TvShowsViewModel(@NonNull Application application) {
        super(application);
        prefsManager = new UserPreferencesManager(application);
        loadInitialData();
    }

    private void loadInitialData() {
        repository.fetchTrendingTv(trendingTv);
        repository.fetchPopularTv(popularTv);
        filterByGenre(null);
    }

    public void filterByGenre(Integer tvGenreId) {
        Set<String> languages = prefsManager.getSelectedLanguages();
        String country = prefsManager.getSelectedCountry();
        String genresQuery = (tvGenreId != null)
                ? String.valueOf(tvGenreId)
                : PreferenceOptionsProvider.buildTvGenreQuery(prefsManager.getSelectedGenres());

        repository.fetchPersonalizedTvShows(languages, genresQuery, country, "popularity.desc", discoverTv);
    }

    public LiveData<List<MediaItem>> getDiscoverTv() { return discoverTv; }
    public LiveData<List<MediaItem>> getTrendingTv() { return trendingTv; }
    public LiveData<List<MediaItem>> getPopularTv() { return popularTv; }
}