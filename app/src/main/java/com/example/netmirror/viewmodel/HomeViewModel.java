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

public class HomeViewModel extends AndroidViewModel {
    private final MediaRepository repository = new MediaRepository();
    private final UserPreferencesManager prefsManager;

    private final MutableLiveData<List<MediaItem>> trendingMovies = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> popularMovies = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> recommendedMovies = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> recommendedTv = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> favouriteGenreMovies = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> popularInRegion = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> trendingInLanguages = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> uiState = new MutableLiveData<>();

    public HomeViewModel(@NonNull Application application) {
        super(application);
        prefsManager = new UserPreferencesManager(application);
        loadHomeData();
    }

    public void loadHomeData() {
        if (!NetworkUtils.isConnected(getApplication())) {
            uiState.setValue(Resource.error(getApplication().getString(R.string.error_offline)));
            return;
        }
        uiState.setValue(Resource.loading());

        Set<String> languages = prefsManager.getSelectedLanguages();
        String country = prefsManager.getSelectedCountry();
        Set<Integer> genres = prefsManager.getSelectedGenres();

        String movieGenresOr = PreferenceOptionsProvider.buildMovieGenreQuery(genres);
        String tvGenresOr = PreferenceOptionsProvider.buildTvGenreQuery(genres);

        repository.fetchTrendingMovies(trendingMovies, uiState);
        repository.fetchPopularMovies(popularMovies);

        repository.fetchPersonalizedMovies(languages, movieGenresOr, country, "popularity.desc", recommendedMovies);
        repository.fetchPersonalizedTvShows(languages, tvGenresOr, country, "popularity.desc", recommendedTv);
        repository.fetchPersonalizedMovies(null, movieGenresOr, country, "vote_average.desc", favouriteGenreMovies);
        repository.fetchPopularInRegion(country, popularInRegion);
        repository.fetchPersonalizedMovies(languages, null, country, "popularity.desc", trendingInLanguages);
    }

    public LiveData<Resource<Void>> getUiState() { return uiState; }

    public LiveData<List<MediaItem>> getTrendingMovies() { return trendingMovies; }
    public LiveData<List<MediaItem>> getPopularMovies() { return popularMovies; }
    public LiveData<List<MediaItem>> getRecommendedMovies() { return recommendedMovies; }
    public LiveData<List<MediaItem>> getRecommendedTv() { return recommendedTv; }
    public LiveData<List<MediaItem>> getFavouriteGenreMovies() { return favouriteGenreMovies; }
    public LiveData<List<MediaItem>> getPopularInRegion() { return popularInRegion; }
    public LiveData<List<MediaItem>> getTrendingInLanguages() { return trendingInLanguages; }
}
