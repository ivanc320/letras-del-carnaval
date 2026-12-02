package com.example.carnaval.data;

import android.content.ContentValues;
import android.content.Context;

import androidx.sqlite.db.SupportSQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Loads the editable bundled catalogue when the Room database is first created. */
final class CatalogAssetSeeder {
    private CatalogAssetSeeder() {}

    static void seed(Context context, SupportSQLiteDatabase database) {
        try (InputStream input = context.getAssets().open("catalogue.json");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            String catalogue = new String(output.toByteArray(), StandardCharsets.UTF_8);
            if (!catalogue.isEmpty() && catalogue.charAt(0) == '\uFEFF') {
                catalogue = catalogue.substring(1);
            }
            importCatalogue(catalogue, database);
        } catch (IOException | JSONException exception) {
            throw new IllegalStateException("Could not load assets/catalogue.json", exception);
        }
    }

    private static void importCatalogue(String json, SupportSQLiteDatabase database)
            throws JSONException {
        JSONArray performances = new JSONObject(json).getJSONArray("performances");
        database.beginTransaction();
        try {
            for (int i = 0; i < performances.length(); i++) {
                JSONObject performance = performances.getJSONObject(i);
                ContentValues performanceValues = new ContentValues();
                performanceValues.put("groupName", performance.getString("groupName"));
                performanceValues.put("year", performance.getInt("year"));
                performanceValues.put("author", performance.getString("author"));
                long performanceId = database.insert("performances", 0, performanceValues);

                JSONArray songs = performance.optJSONArray("songs");
                if (songs == null) continue;
                for (int j = 0; j < songs.length(); j++) {
                    JSONObject song = songs.getJSONObject(j);
                    ContentValues songValues = new ContentValues();
                    songValues.put("performanceId", performanceId);
                    songValues.put("type", song.getString("type"));
                    songValues.put("title", song.getString("title"));
                    songValues.put("youtubeUrl", song.getString("youtubeUrl"));
                    songValues.put("lyrics", song.getString("lyrics"));
                    database.insert("songs", 0, songValues);
                }
            }
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }
}
