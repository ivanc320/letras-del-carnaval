package com.example.carnaval.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Performance.class, Song.class}, version = 1, exportSchema = false)
public abstract class CarnavalDatabase extends RoomDatabase {
    private static volatile CarnavalDatabase instance;

    public abstract CarnavalDao carnavalDao();

    public static CarnavalDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (CarnavalDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    CarnavalDatabase.class,
                                    "carnaval.db")
                            .addCallback(new Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase database) {
                                    super.onCreate(database);
                                    CatalogAssetSeeder.seed(context.getApplicationContext(), database);
                                }
                            })
                            .build();
                }
            }
        }
        return instance;
    }
}
