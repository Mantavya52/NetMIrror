package com.example.netmirror.repository;

import androidx.annotation.Nullable;
import androidx.lifecycle.MutableLiveData;

import com.example.netmirror.model.CastMember;
import com.example.netmirror.model.CreditsResponse;
import com.example.netmirror.model.MediaDetail;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.model.PagedResponse;
import com.example.netmirror.model.VideoItem;
import com.example.netmirror.model.VideoResponse;
import com.example.netmirror.network.RetrofitClient;
import com.example.netmirror.network.TmdbApiService;
import com.example.netmirror.util.Resource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MediaRepository {
    private final TmdbApiService api = RetrofitClient.getApiService();

    /** Reusable helper to run any paged TMDB call and post results to LiveData. */
    private void fetchList(Call<PagedResponse<MediaItem>> call, MutableLiveData<List<MediaItem>> target) {
        fetchList(call, target, null);
    }

    private void fetchList(Call<PagedResponse<MediaItem>> call,
                           MutableLiveData<List<MediaItem>> target,
                           @Nullable MutableLiveData<Resource<Void>> stateTarget) {
        call.enqueue(new Callback<PagedResponse<MediaItem>>() {
            @Override
            public void onResponse(Call<PagedResponse<MediaItem>> c, Response<PagedResponse<MediaItem>> res) {
                if (res.isSuccessful() && res.body() != null && res.body().getResults() != null) {
                    target.postValue(res.body().getResults());
                    if (stateTarget != null) stateTarget.postValue(Resource.success(null));
                } else {
                    target.postValue(Collections.emptyList());
                    if (stateTarget != null) stateTarget.postValue(Resource.error("Unable to load content right now."));
                }
            }

            @Override
            public void onFailure(Call<PagedResponse<MediaItem>> c, Throwable t) {
                target.postValue(Collections.emptyList());
                if (stateTarget != null) stateTarget.postValue(Resource.error("Network error. Please try again."));
            }
        });
    }

    public void fetchMediaDetails(int id, String mediaType, MutableLiveData<MediaDetail> target) {
        fetchMediaDetails(id, mediaType, target, null);
    }

    public void fetchMediaDetails(int id, String mediaType,
                                  MutableLiveData<MediaDetail> target,
                                  @Nullable MutableLiveData<Resource<Void>> stateTarget) {
        Call<MediaDetail> call = "tv".equals(mediaType) ? api.getTvDetails(id) : api.getMovieDetails(id);
        call.enqueue(new Callback<MediaDetail>() {
            @Override
            public void onResponse(Call<MediaDetail> c, Response<MediaDetail> res) {
                if (res.isSuccessful() && res.body() != null) {
                    target.postValue(res.body());
                    if (stateTarget != null) stateTarget.postValue(Resource.success(null));
                } else {
                    target.postValue(null);
                    if (stateTarget != null) stateTarget.postValue(Resource.error("Unable to load details."));
                }
            }
            @Override
            public void onFailure(Call<MediaDetail> c, Throwable t) {
                target.postValue(null);
                if (stateTarget != null) stateTarget.postValue(Resource.error("Network error. Please try again."));
            }
        });
    }
    public void fetchCast(int id, String mediaType, MutableLiveData<List<CastMember>> target) {
        Call<CreditsResponse> call = "tv".equals(mediaType) ? api.getTvCredits(id) : api.getMovieCredits(id);
        call.enqueue(new Callback<CreditsResponse>() {
            @Override
            public void onResponse(Call<CreditsResponse> c, Response<CreditsResponse> res) {
                if (res.isSuccessful() && res.body() != null && res.body().getCast() != null) {
                    List<CastMember> fullCast = res.body().getCast();
                    target.postValue(fullCast.size() > 20 ? fullCast.subList(0, 20) : fullCast);
                } else {
                    target.postValue(Collections.emptyList());
                }
            }
            @Override
            public void onFailure(Call<CreditsResponse> c, Throwable t) {
                target.postValue(Collections.emptyList());
            }
        });
    }
    public void fetchTrailerKey(int id, String mediaType, MutableLiveData<String> target) {
        Call<VideoResponse> call = "tv".equals(mediaType) ? api.getTvVideos(id) : api.getMovieVideos(id);
        call.enqueue(new Callback<VideoResponse>() {
            @Override
            public void onResponse(Call<VideoResponse> c, Response<VideoResponse> res) {
                if (res.isSuccessful() && res.body() != null && res.body().getResults() != null) {
                    String fallbackKey = null;
                    for (VideoItem video : res.body().getResults()) {
                        if ("YouTube".equalsIgnoreCase(video.getSite())) {
                            if ("Trailer".equalsIgnoreCase(video.getType())) {
                                target.postValue(video.getKey());
                                return;
                            }
                            if (fallbackKey == null) {
                                fallbackKey = video.getKey();
                            }
                        }
                    }
                    target.postValue(fallbackKey);
                } else {
                    target.postValue(null);
                }
            }
            @Override
            public void onFailure(Call<VideoResponse> c, Throwable t) {
                target.postValue(null);
            }
        });
    }
    public void fetchSimilar(int id, String mediaType, MutableLiveData<List<MediaItem>> target) {
        Call<PagedResponse<MediaItem>> call = "tv".equals(mediaType)
                ? api.getSimilarTv(id, 1)
                : api.getSimilarMovies(id, 1);
        fetchList(call, target);
    }



    /**
     * Runs multiple per-language TMDB calls in parallel and interleaves results round-robin
     * so every selected language has equal representation without duplicates.
     */
    private void fetchMultiLanguage(List<Call<PagedResponse<MediaItem>>> calls,
                                    MutableLiveData<List<MediaItem>> target) {
        fetchMultiLanguage(calls, target, null);
    }

    private void fetchMultiLanguage(List<Call<PagedResponse<MediaItem>>> calls,
                                    MutableLiveData<List<MediaItem>> target,
                                    @Nullable MutableLiveData<Resource<Void>> stateTarget) {
        if (calls == null || calls.isEmpty()) {
            target.postValue(Collections.emptyList());
            if (stateTarget != null) stateTarget.postValue(Resource.success(null));
            return;
        }
        int total = calls.size();
        List<List<MediaItem>> perLanguageResults = new ArrayList<>(Collections.nCopies(total, Collections.emptyList()));
        AtomicInteger remaining = new AtomicInteger(total);
        AtomicBoolean anySuccess = new AtomicBoolean(false);

        for (int i = 0; i < total; i++) {
            final int index = i;
            calls.get(i).enqueue(new Callback<PagedResponse<MediaItem>>() {
                @Override
                public void onResponse(Call<PagedResponse<MediaItem>> c, Response<PagedResponse<MediaItem>> res) {
                    if (res.isSuccessful() && res.body() != null && res.body().getResults() != null) {
                        anySuccess.set(true);
                        synchronized (perLanguageResults) {
                            perLanguageResults.set(index, res.body().getResults());
                        }
                    }
                    if (remaining.decrementAndGet() == 0) {
                        target.postValue(mergeRoundRobinUnique(perLanguageResults));
                        if (stateTarget != null) {
                            stateTarget.postValue(anySuccess.get()
                                    ? Resource.success(null)
                                    : Resource.error("Unable to load content right now."));
                        }
                    }
                }

                @Override
                public void onFailure(Call<PagedResponse<MediaItem>> c, Throwable t) {
                    if (remaining.decrementAndGet() == 0) {
                        target.postValue(mergeRoundRobinUnique(perLanguageResults));
                        if (stateTarget != null) {
                            stateTarget.postValue(anySuccess.get()
                                    ? Resource.success(null)
                                    : Resource.error("Network error. Please try again."));
                        }
                    }
                }
            });
        }
    }

    private List<MediaItem> mergeRoundRobinUnique(List<List<MediaItem>> lists) {
        Map<Integer, MediaItem> uniqueById = new LinkedHashMap<>();
        int maxLen = 0;
        for (List<MediaItem> list : lists) {
            if (list.size() > maxLen) {
                maxLen = list.size();
            }
        }
        for (int pos = 0; pos < maxLen; pos++) {
            for (List<MediaItem> list : lists) {
                if (pos < list.size()) {
                    MediaItem item = list.get(pos);
                    uniqueById.putIfAbsent(item.getId(), item);
                }
            }
        }
        return new ArrayList<>(uniqueById.values());
    }

    public void fetchTrendingMovies(MutableLiveData<List<MediaItem>> target) {
        fetchTrendingMovies(target, null);
    }

    public void fetchTrendingMovies(MutableLiveData<List<MediaItem>> target,
                                    @Nullable MutableLiveData<Resource<Void>> stateTarget) {
        fetchList(api.getTrendingMovies("day"), target, stateTarget);
    }

    public void fetchPopularMovies(MutableLiveData<List<MediaItem>> target) {
        fetchList(api.getPopularMovies(1), target);
    }

    public void fetchPopularInRegion(String regionCode, MutableLiveData<List<MediaItem>> target) {
        String region = (regionCode != null && !regionCode.isEmpty()) ? regionCode : null;
        fetchList(api.getPopularMovies(region, 1), target);
    }

    public void fetchPersonalizedMovies(Set<String> languages, String movieGenresOr,
                                        String regionCode, String sortBy,
                                        MutableLiveData<List<MediaItem>> target) {
        fetchPersonalizedMovies(languages, movieGenresOr, regionCode, sortBy, target, null);
    }

    public void fetchPersonalizedMovies(Set<String> languages, String movieGenresOr,
                                        String regionCode, String sortBy,
                                        MutableLiveData<List<MediaItem>> target,
                                        @Nullable MutableLiveData<Resource<Void>> stateTarget) {
        String region = (regionCode != null && !regionCode.isEmpty()) ? regionCode : null;
        if (languages == null || languages.isEmpty()) {
            fetchList(api.discoverMovies(null, movieGenresOr, region, region, sortBy, 1), target, stateTarget);
            return;
        }
        List<Call<PagedResponse<MediaItem>>> calls = new ArrayList<>();
        for (String lang : languages) {
            calls.add(api.discoverMovies(lang, movieGenresOr, region, region, sortBy, 1));
        }
        fetchMultiLanguage(calls, target, stateTarget);
    }

    public void fetchPersonalizedTvShows(Set<String> languages, String tvGenresOr,
                                         String watchRegionCode, String sortBy,
                                         MutableLiveData<List<MediaItem>> target) {
        fetchPersonalizedTvShows(languages, tvGenresOr, watchRegionCode, sortBy, target, null);
    }

    public void fetchPersonalizedTvShows(Set<String> languages, String tvGenresOr,
                                         String watchRegionCode, String sortBy,
                                         MutableLiveData<List<MediaItem>> target,
                                         @Nullable MutableLiveData<Resource<Void>> stateTarget) {
        String region = (watchRegionCode != null && !watchRegionCode.isEmpty()) ? watchRegionCode : null;
        if (languages == null || languages.isEmpty()) {
            fetchList(api.discoverTvShows(null, tvGenresOr, region, sortBy, 1), target, stateTarget);
            return;
        }
        List<Call<PagedResponse<MediaItem>>> calls = new ArrayList<>();
        for (String lang : languages) {
            calls.add(api.discoverTvShows(lang, tvGenresOr, region, sortBy, 1));
        }
        fetchMultiLanguage(calls, target, stateTarget);
    }

    public void fetchBollywoodMovies(MutableLiveData<List<MediaItem>> target) {
        fetchList(api.discoverMovies("hi", null, "popularity.desc", 1), target);
    }

    public void fetchIndianWebSeries(MutableLiveData<List<MediaItem>> target) {
        fetchList(api.discoverTvShows("hi", null, "popularity.desc", 1), target);
    }

    public void fetchTopRatedMovies(MutableLiveData<List<MediaItem>> target) {
        fetchList(api.getTopRatedMovies(1), target);
    }
    public void fetchTrendingTv(MutableLiveData<List<MediaItem>> target) {
        fetchList(api.getTrendingTv("day"), target);
    }
    public void fetchPopularTv(MutableLiveData<List<MediaItem>> target) {
        fetchList(api.getPopularTv(1), target);
    }
    public void searchMulti(String query, MutableLiveData<List<MediaItem>> target) {
        searchMulti(query, target, null);
    }

    public void searchMulti(String query, MutableLiveData<List<MediaItem>> target,
                            @Nullable MutableLiveData<Resource<Void>> stateTarget) {
        api.searchMulti(query, 1).enqueue(new Callback<PagedResponse<MediaItem>>() {
            @Override
            public void onResponse(Call<PagedResponse<MediaItem>> c, Response<PagedResponse<MediaItem>> res) {
                if (res.isSuccessful() && res.body() != null && res.body().getResults() != null) {
                    List<MediaItem> filtered = new ArrayList<>();
                    for (MediaItem item : res.body().getResults()) {
                        // Keep only movies and TV shows (skip "person" results)
                        if (!"person".equalsIgnoreCase(item.getMediaType())) {
                            filtered.add(item);
                        }
                    }
                    target.postValue(filtered);
                    if (stateTarget != null) stateTarget.postValue(Resource.success(null));
                } else {
                    target.postValue(Collections.emptyList());
                    if (stateTarget != null) stateTarget.postValue(Resource.error("Search failed. Please try again."));
                }
            }
            @Override
            public void onFailure(Call<PagedResponse<MediaItem>> c, Throwable t) {
                target.postValue(Collections.emptyList());
                if (stateTarget != null) stateTarget.postValue(Resource.error("Network error. Please try again."));
            }
        });
    }
}
