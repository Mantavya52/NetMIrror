package com.example.netmirror.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface WatchlistDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(WatchlistEntity item);

    @Query("DELETE FROM watchlist WHERE id = :id AND media_type = :mediaType")
    void delete(int id, String mediaType);

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE id = :id AND media_type = :mediaType)")
    LiveData<Boolean> isInWatchlist(int id, String mediaType);

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE id = :id AND media_type = :mediaType)")
    boolean isInWatchlistSync(int id, String mediaType);

    @Query("SELECT * FROM watchlist ORDER BY added_at DESC")
    LiveData<List<WatchlistEntity>> getAll();

    @Query("SELECT COUNT(*) FROM watchlist")
    LiveData<Integer> getCount();
}