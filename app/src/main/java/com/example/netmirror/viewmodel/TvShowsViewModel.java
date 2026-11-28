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

public class TvShowsViewModel extends AndroidViewModel {
    private final MediaRepository repository = new MediaRepository();
    private final UserPreferencesManager prefsManager;

    private final MutableLiveData<List<MediaItem>> discoverTv = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> trendingTv = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> popularTv = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> uiState = new MutableLiveData<>();
    private Integer lastGenreId = null;

    public TvShowsViewModel(@NonNull Application application) {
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
        repository.fetchTrendingTv(trendingTv);
        repository.fetchPopularTv(popularTv);
        filterByGenre(null);
    }

    public void filterByGenre(Integer tvGenreId) {
        lastGenreId = tvGenreId;
        if (!NetworkUtils.isConnected(getApplication())) {
            uiState.setValue(Resource.error(getApplication().getString(R.string.error_offline)));
            return;
        }
        uiState.setValue(Resource.loading());
        Set<String> languages = prefsManager.getSelectedLanguages();
        String country = prefsManager.getSelectedCountry();
        String genresQuery = (tvGenreId != null)
                ? String.valueOf(tvGenreId)
                : PreferenceOptionsProvider.buildTvGenreQuery(prefsManager.getSelectedGenres());

        repository.fetchPersonalizedTvShows(languages, genresQuery, country, "popularity.desc", discoverTv, uiState);
    }

    public LiveData<Resource<Void>> getUiState() { return uiState; }

    public LiveData<List<MediaItem>> getDiscoverTv() { return discoverTv; }
    public LiveData<List<MediaItem>> getTrendingTv() { return trendingTv; }
    public LiveData<List<MediaItem>> getPopularTv() { return popularTv; }
}