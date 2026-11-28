package com.example.netmirror.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class VideoResponse {
    @SerializedName("results")
    private List<VideoItem> results;

    public List<VideoItem> getResults() {
        return results;
    }
}