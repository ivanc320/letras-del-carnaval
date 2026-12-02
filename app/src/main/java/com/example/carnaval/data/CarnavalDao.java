package com.example.carnaval.data;

import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

@Dao
public interface CarnavalDao {
    @Query("SELECT * FROM performances " +
            "WHERE groupName LIKE '%' || :query || '%' " +
            "OR author LIKE '%' || :query || '%' " +
            "ORDER BY year DESC, groupName COLLATE NOCASE")
    List<Performance> searchPerformances(String query);

    @Query("SELECT * FROM songs WHERE performanceId = :performanceId " +
            "ORDER BY CASE type " +
            "WHEN 'PRESENTACION' THEN 0 WHEN 'PASODOBLE' THEN 1 " +
            "WHEN 'POPURRI' THEN 2 ELSE 3 END, id")
    List<Song> getSongs(long performanceId);

}
