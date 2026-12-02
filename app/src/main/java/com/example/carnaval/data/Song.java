package com.example.carnaval.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** A song belonging to one performance. Store the type as a stable value such as PRESENTACION. */
@Entity(
        tableName = "songs",
        foreignKeys = @ForeignKey(
                entity = Performance.class,
                parentColumns = "id",
                childColumns = "performanceId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("performanceId"), @Index("type")})
public class Song {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long performanceId;
    @NonNull public String type;
    @NonNull public String title;
    @NonNull public String youtubeUrl;
    @NonNull public String lyrics;

    public Song(long performanceId, @NonNull String type, @NonNull String title,
                @NonNull String youtubeUrl, @NonNull String lyrics) {
        this.performanceId = performanceId;
        this.type = type;
        this.title = title;
        this.youtubeUrl = youtubeUrl;
        this.lyrics = lyrics;
    }
}
