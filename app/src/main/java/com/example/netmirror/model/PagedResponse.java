package com.example.netmirror.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PagedResponse<T> {
    @SerializedName("page")
    private int page;
    @SerializedName("results")
    private List<T> results;
    @SerializedName("total_pages")
    private int totalPages;
    public int getPage() {
        return page;
    }
    public List<T> getResults() {
        return results;
    }
    public int getTotalPages() {
        return totalPages;
    }
}
