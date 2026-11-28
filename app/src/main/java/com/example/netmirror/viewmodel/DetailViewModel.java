package com.example.netmirror.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror.model.CastMember;
import com.example.netmirror.model.MediaDetail;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.repository.MediaRepository;

import java.util.List;

public class DetailViewModel extends ViewModel {
    private final MediaRepository repository = new MediaRepository();

    private final MutableLiveData<MediaDetail> detail = new MutableLiveData<>();
    private final MutableLiveData<List<CastMember>> cast = new MutableLiveData<>();
    private final MutableLiveData<String> trailerKey = new MutableLiveData<>();
    private final MutableLiveData<List<MediaItem>> similar = new MutableLiveData<>();

    public void load(int mediaId, String mediaType) {
        repository.fetchMediaDetails(mediaId, mediaType, detail);
        repository.fetchCast(mediaId, mediaType, cast);
        repository.fetchTrailerKey(mediaId, mediaType, trailerKey);
        repository.fetchSimilar(mediaId, mediaType, similar);
    }

    public LiveData<MediaDetail> getDetail() { return detail; }
    public LiveData<List<CastMember>> getCast() { return cast; }
    public LiveData<String> getTrailerKey() { return trailerKey; }
    public LiveData<List<MediaItem>> getSimilar() { return similar; }
}