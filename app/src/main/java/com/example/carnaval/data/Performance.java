package com.example.carnaval.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** A group's entry for one particular Carnival year. */
@Entity(
        tableName = "performances",
        indices = {@Index("groupName"), @Index("author"), @Index("year")})
public class Performance {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String groupName;
    public int year;
    @NonNull public String author;

    public Performance(@NonNull String groupName, int year, @NonNull String author) {
        this.groupName = groupName;
        this.year = year;
        this.author = author;
    }
}
