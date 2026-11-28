package com.example.netmirror.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.netmirror.R;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.repository.MediaRepository;
import com.example.netmirror.util.NetworkUtils;
import com.example.netmirror.util.Resource;

import java.util.Collections;
import java.util.List;

public class SearchViewModel extends AndroidViewModel {
    private final MediaRepository repository = new MediaRepository();
    private final MutableLiveData<List<MediaItem>> searchResults = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> uiState = new MutableLiveData<>(Resource.success(null));
    private String lastQuery = "";

    public SearchViewModel(@NonNull Application application) {
        super(application);
    }

    public void search(String query) {
        lastQuery = query != null ? query.trim() : "";
        if (lastQuery.isEmpty()) {
            searchResults.setValue(Collections.emptyList());
            uiState.setValue(Resource.success(null));
            return;
        }
        if (!NetworkUtils.isConnected(getApplication())) {
            uiState.setValue(Resource.error(getApplication().getString(R.string.error_offline)));
            return;
        }
        uiState.setValue(Resource.loading());
        repository.searchMulti(lastQuery, searchResults, uiState);
    }

    public void retry() {
        search(lastQuery);
    }

    public LiveData<List<MediaItem>> getSearchResults() {
        return searchResults;
    }

    public LiveData<Resource<Void>> getUiState() {
        return uiState;
    }
}
