package com.example.netmirror.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CreditsResponse {
    @SerializedName("cast")
    private List<CastMember> cast;

    public List<CastMember> getCast() {
        return cast;
    }
}