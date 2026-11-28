package com.example.netmirror.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
    private final MutableLiveData<Resource<Void>> uiState = new MutableLiveData<>();
    @Nullable
    private Integer lastGenreId = null;

    public MoviesViewModel(@NonNull Application application) {
        super(application);
        prefsManager = new UserPreferencesManager(application);
        filterByGenre(null); // null = "All" (uses user's onboarding genres)
    }

    public void retry() {
        filterByGenre(lastGenreId);
    }

    public void filterByGenre(@Nullable Integer movieGenreId) {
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

    @Nullable
    public Integer getSelectedGenreId() {
        return lastGenreId;
    }

    public LiveData<Resource<Void>> getUiState() {
        return uiState;
    }

    public LiveData<List<MediaItem>> getDiscoverMovies() {
        return discoverMovies;
    }
}
