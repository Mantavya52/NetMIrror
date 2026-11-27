package com.example.netmirror.network;

import com.example.netmirror.BuildConfig;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton Retrofit client for TMDB.
 *
 * Requests go to the NetMirror Cloudflare Worker (BuildConfig.TMDB_BASE_URL), which adds
 * the TMDB API key server-side, so the app itself never holds the key.
 */
public final class RetrofitClient {

    private static volatile TmdbApiService apiService;

    private RetrofitClient() {
        // Private constructor prevents direct instantiation
    }

    public static TmdbApiService getApiService() {
        if (apiService == null) {
            synchronized (RetrofitClient.class) {
                if (apiService == null) {
                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(BuildConfig.TMDB_BASE_URL)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();

                    apiService = retrofit.create(TmdbApiService.class);
                }
            }
        }
        return apiService;
    }
}
