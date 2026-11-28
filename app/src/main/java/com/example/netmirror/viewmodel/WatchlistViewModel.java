package com.example.netmirror.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.example.netmirror.database.AppDatabase;
import com.example.netmirror.database.WatchlistEntity;
import com.example.netmirror.model.MediaItem;

import java.util.ArrayList;
import java.util.List;

public class WatchlistViewModel extends AndroidViewModel {
    private final LiveData<List<WatchlistEntity>> allEntities;
    private final MediatorLiveData<List<MediaItem>> filteredItems = new MediatorLiveData<>();

    @Nullable
    private String currentFilterType = null; // null = All, "movie", or "tv"
    private List<WatchlistEntity> latestEntities = new ArrayList<>();

    public WatchlistViewModel(@NonNull Application application) {
        super(application);
        allEntities = AppDatabase.getInstance(application).watchlistDao().getAll();
        filteredItems.addSource(allEntities, entities -> {
            latestEntities = entities != null ? entities : new ArrayList<>();
            applyFilter();
        });
    }

    public void setFilter(@Nullable String mediaType) {
        currentFilterType = mediaType;
        applyFilter();
    }

    private void applyFilter() {
        List<MediaItem> result = new ArrayList<>();
        for (WatchlistEntity entity : latestEntities) {
            if (currentFilterType == null || currentFilterType.equals(entity.mediaType)) {
                result.add(entity.toMediaItem());
            }
        }
        filteredItems.setValue(result);
    }

    public LiveData<List<MediaItem>> getWatchlistItems() {
        return filteredItems;
    }
}