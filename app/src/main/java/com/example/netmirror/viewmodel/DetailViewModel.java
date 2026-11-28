package com.example.netmirror.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.netmirror.R;
import com.example.netmirror.database.AppDatabase;
import com.example.netmirror.database.WatchlistDao;
import com.example.netmirror.database.WatchlistEntity;
import com.example.netmirror.model.CastMember;
import com.example.netmirror.model.MediaDetail;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.repository.MediaRepository;
import com.example.netmirror.util.NetworkUtils;
import com.example.netmirror.util.Resource;

import java.util.List;

public class DetailViewModel extends AndroidViewModel {
    private final MediaRepository repository = new MediaRepository();
    private final WatchlistDao watchlistDao;

    private final MutableLiveData<MediaDetail> detail = new MutableLiveData<>();
    private final MutableLiveData<List<CastMember>> cast = new MutableLiveData<>();
    private final MutableLiveData<String> trailerKey = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> similar = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> uiState = new MutableLiveData<>();

    public DetailViewModel(@NonNull Application application) {
        super(application);
        watchlistDao = AppDatabase.getInstance(application).watchlistDao();
    }

    public void load(int mediaId, String mediaType) {
        if (!NetworkUtils.isConnected(getApplication())) {
            uiState.setValue(Resource.error(getApplication().getString(R.string.error_offline)));
            return;
        }
        uiState.setValue(Resource.loading());
        repository.fetchMediaDetails(mediaId, mediaType, detail, uiState);
        repository.fetchCast(mediaId, mediaType, cast);
        repository.fetchTrailerKey(mediaId, mediaType, trailerKey);
        repository.fetchSimilar(mediaId, mediaType, similar);
    }

    public LiveData<Resource<Void>> getUiState() { return uiState; }

    public LiveData<Boolean> isInWatchlist(int mediaId, String mediaType) {
        return watchlistDao.isInWatchlist(mediaId, mediaType);
    }

    public void toggleWatchlist(MediaDetail currentDetail, String mediaType) {
        if (currentDetail == null) return;
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int id = currentDetail.getId();
            if (watchlistDao.isInWatchlistSync(id, mediaType)) {
                watchlistDao.delete(id, mediaType);
            } else {
                watchlistDao.insert(WatchlistEntity.fromDetail(currentDetail, mediaType));
            }
        });
    }

    public LiveData<MediaDetail> getDetail() { return detail; }
    public LiveData<List<CastMember>> getCast() { return cast; }
    public LiveData<String> getTrailerKey() { return trailerKey; }
    public LiveData<List<MediaItem>> getSimilar() { return similar; }
}