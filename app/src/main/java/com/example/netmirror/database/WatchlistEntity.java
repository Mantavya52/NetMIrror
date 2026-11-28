package com.example.netmirror.database;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;

import com.example.netmirror.model.MediaDetail;
import com.example.netmirror.model.MediaItem;

@Entity(tableName = "watchlist", primaryKeys = {"id", "media_type"})
public class WatchlistEntity {

    public int id;

    @NonNull
    @ColumnInfo(name = "media_type")
    public String mediaType = "movie";

    public String title;

    @ColumnInfo(name = "poster_path")
    public String posterPath;

    @ColumnInfo(name = "backdrop_path")
    public String backdropPath;

    @ColumnInfo(name = "release_date")
    public String releaseDate;

    @ColumnInfo(name = "vote_average")
    public double voteAverage;

    @ColumnInfo(name = "added_at")
    public long addedAt;

    public WatchlistEntity() {
    }

    public static WatchlistEntity fromDetail(MediaDetail detail, @NonNull String mediaType) {
        WatchlistEntity entity = new WatchlistEntity();
        entity.id = detail.getId();
        entity.mediaType = mediaType;
        entity.title = detail.getDisplayTitle();
        entity.posterPath = detail.getPosterPath();
        entity.backdropPath = detail.getBackdropPath();
        entity.releaseDate = detail.getDisplayDate();
        entity.voteAverage = detail.getVoteAverage();
        entity.addedAt = System.currentTimeMillis();

        Log.d("TAG", "fromDetail: " + entity);
        return entity;
    }

    public MediaItem toMediaItem() {
        return MediaItem.fromWatchlist(
                id, mediaType, title, posterPath, backdropPath, releaseDate, voteAverage
        );
    }
}