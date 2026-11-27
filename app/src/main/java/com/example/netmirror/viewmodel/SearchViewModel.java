package com.example.netmirror.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror.model.MediaItem;
import com.example.netmirror.repository.MediaRepository;

import java.util.Collections;
import java.util.List;

public class SearchViewModel extends ViewModel {
    private final MediaRepository repository = new MediaRepository();
    private final MutableLiveData<List<MediaItem>> searchResults = new MutableLiveData<>();

    public void search(String query) {
        if (query == null || query.trim().isEmpty()) {
            searchResults.setValue(Collections.emptyList());
            return;
        }
        repository.searchMulti(query.trim(), searchResults);
    }

    public LiveData<List<MediaItem>> getSearchResults() {
        return searchResults;
    }
}