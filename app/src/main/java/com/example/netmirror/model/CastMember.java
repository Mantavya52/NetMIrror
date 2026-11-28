package com.example.netmirror.model;

import com.google.gson.annotations.SerializedName;

public class CastMember {
    private static final String PROFILE_BASE = "https://image.tmdb.org/t/p/w185";

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("character")
    private String character;

    @SerializedName("profile_path")
    private String profilePath;

    public int getId() { return id; }
    public String getName() { return name != null ? name : ""; }
    public String getCharacter() { return character != null ? character : ""; }
    public String getFullProfileUrl() {
        return profilePath != null ? PROFILE_BASE + profilePath : null;
    }
}