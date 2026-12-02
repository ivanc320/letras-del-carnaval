package com.example.carnaval;

import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.carnaval.data.CarnavalDatabase;
import com.example.carnaval.data.Performance;
import com.example.carnaval.data.Song;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** First catalogue screen: search performances and browse their songs and lyrics. */
public class MainActivity extends AppCompatActivity {
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private LinearLayout content;
    private LinearLayout searchScreenRoot;
    private EditText searchField;
    private WebView activePlayer;
    private long selectedPerformanceId = -1;
    private Performance activePerformance;
    private boolean readingSong;
    private OnBackPressedCallback songBackCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStatusBarColorCompat(color(R.color.theater_burgundy_primary));
        showSearchScreen();
    }

    private void showSearchScreen() {
        readingSong = false;
        releaseSongPlayer();
        setStatusBarColorCompat(color(R.color.theater_burgundy_primary));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(color(R.color.theater_background_light));
        root.setPadding(dp(20), dp(12), dp(20), 0);

        TextView title = text("Carnaval de Cádiz", 28, 0xFF421437, true);
        MaterialCardView header = new MaterialCardView(this);
        header.setCardBackgroundColor(color(R.color.theater_burgundy_primary));
        header.setRadius(dp(18));
        header.setCardElevation(dp(2));
        LinearLayout headerContent = new LinearLayout(this);
        headerContent.setOrientation(LinearLayout.VERTICAL);
        header.addView(headerContent, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        title.setTextColor(0xFFFFFFFF);
        title.setPadding(dp(16), dp(12), dp(16), dp(2));
        headerContent.addView(title, matchWrap());
        TextView subtitle = text("Busca una agrupación o su autor", 15, 0xFF625761, false);
        subtitle.setTextColor(color(R.color.theater_gold));
        subtitle.setPadding(dp(16), dp(4), dp(16), dp(14));
        headerContent.addView(subtitle, matchWrap());
        root.addView(header, matchWrap());

        searchField = new EditText(this);
        searchField.setSingleLine(true);
        searchField.setHint("Agrupación o autor");
        searchField.setTextSize(16);
        searchField.setPadding(dp(14), dp(10), dp(14), dp(10));
        searchField.setTextColor(color(R.color.theater_text_dark));
        searchField.setHintTextColor(color(R.color.theater_artist_text));
        searchField.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                color(R.color.theater_gold)));
        LinearLayout.LayoutParams searchParams = matchWrap();
        searchParams.topMargin = dp(14);
        root.addView(searchField, searchParams);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(16), 0, dp(24));
        scroll.addView(content);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(scroll, scrollParams);
        searchScreenRoot = root;
        setContentView(root);
        applySystemInsets(root, 20, 12, 0);

        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                selectedPerformanceId = -1;
                loadPerformances(s.toString().trim());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        loadPerformances("");
    }

    private void loadPerformances(String query) {
        databaseExecutor.execute(() -> {
            List<Performance> performances = CarnavalDatabase.getInstance(this)
                    .carnavalDao().searchPerformances(query);
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (selectedPerformanceId != -1) return;
                content.removeAllViews();
                boolean showingSuggestions = query.isEmpty();
                if (showingSuggestions) {
                    TextView suggestions = text("Sugerencias", 18, color(R.color.theater_gold), true);
                    suggestions.setPadding(0, 0, 0, dp(12));
                    content.addView(suggestions, matchWrap());
                }
                if (performances.isEmpty()) {
                    content.addView(text("No se encontraron agrupaciones.", 16,
                            color(R.color.theater_artist_text), false));
                    return;
                }
                int count = Math.min(performances.size(), showingSuggestions ? 5 : performances.size());
                for (int i = 0; i < count; i++) addPerformanceCard(performances.get(i));
            });
        });
    }

    private void addPerformanceCard(Performance performance) {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(color(R.color.theater_card_light));
        card.setRadius(dp(16));
        card.setCardElevation(dp(2));
        card.setStrokeColor(color(R.color.theater_gold));
        card.setStrokeWidth(dp(1));
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(16), dp(14), dp(16), dp(14));
        details.addView(text(performance.groupName, 20, color(R.color.theater_text_dark), true));
        details.addView(text(performance.year + (performance.author.isEmpty() ? "" : "  ·  " + performance.author),
                15, color(R.color.theater_artist_text), false));
        card.addView(details);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        content.addView(card, params);
        card.setOnClickListener(view -> showSongs(performance));
    }

    private void showSongs(Performance performance) {
        readingSong = false;
        setSongBackHandling(false);
        releaseSongPlayer();
        setContentView(searchScreenRoot);
        ViewCompat.requestApplyInsets(searchScreenRoot);
        setStatusBarColorCompat(color(R.color.theater_burgundy_primary));
        selectedPerformanceId = performance.id;
        activePerformance = performance;
        databaseExecutor.execute(() -> {
            List<Song> songs = CarnavalDatabase.getInstance(this)
                    .carnavalDao().getSongs(performance.id);
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                content.removeAllViews();
                TextView back = text("‹  Todas las agrupaciones", 15,
                        color(R.color.theater_burgundy_primary), true);
                back.setPadding(0, 0, 0, dp(12));
                back.setOnClickListener(view -> {
                    selectedPerformanceId = -1;
                    loadPerformances(searchField.getText().toString().trim());
                });
                content.addView(back);
                TextView groupTitle = text(performance.groupName, 26, 0xFFFFFFFF, true);
                groupTitle.setGravity(Gravity.CENTER_HORIZONTAL);
                groupTitle.setBackgroundColor(color(R.color.theater_burgundy_primary));
                groupTitle.setPadding(dp(12), dp(12), dp(12), dp(4));
                content.addView(groupTitle, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                TextView groupDetails = text(performance.year + (performance.author.isEmpty() ? "" : "  ·  " + performance.author),
                        16, color(R.color.theater_gold), false);
                groupDetails.setGravity(Gravity.CENTER_HORIZONTAL);
                groupDetails.setBackgroundColor(color(R.color.theater_burgundy_primary));
                groupDetails.setPadding(dp(12), 0, dp(12), dp(12));
                content.addView(groupDetails, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                if (songs.isEmpty()) {
                    TextView empty = text("Todavía no hay canciones en el catálogo.",
                            16, color(R.color.theater_artist_text), false);
                    empty.setPadding(0, dp(20), 0, 0);
                    content.addView(empty);
                    return;
                }
                String lastType = "";
                for (Song song : songs) {
                    if (!song.type.equals(lastType)) {
                        lastType = song.type;
                        TextView heading = text(formatType(song.type), 18,
                                color(R.color.theater_burgundy_primary), true);
                        heading.setGravity(Gravity.CENTER_HORIZONTAL);
                        heading.setPadding(0, dp(20), 0, dp(8));
                        content.addView(heading);
                    }
                    addSongCard(song);
                }
            });
        });
    }

    private void addSongCard(Song song) {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(color(R.color.theater_card_light));
        card.setRadius(dp(14));
        card.setStrokeColor(color(R.color.theater_gold));
        card.setStrokeWidth(dp(1));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(12), dp(14), dp(14));
        body.addView(text(song.title, 17, color(R.color.theater_text_dark), true));
        body.addView(text("Toca para ver la letra y el vídeo", 14,
                color(R.color.theater_artist_text), false));
        card.addView(body);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        content.addView(card, params);
        card.setOnClickListener(view -> showSong(song));
    }

    private void showSong(Song song) {
        releaseSongPlayer();
        readingSong = true;
        setSongBackHandling(true);
        setStatusBarColorCompat(color(R.color.theater_background_dark));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(color(R.color.theater_background_dark));
        root.setPadding(dp(16), dp(10), dp(16), dp(8));

        TextView back = text("‹  Volver a las canciones", 15, color(R.color.theater_gold), true);
        back.setPadding(0, 0, 0, dp(10));
        back.setOnClickListener(view -> {
            if (activePerformance != null) showSongs(activePerformance);
        });
        root.addView(back, matchWrap());
        root.addView(text(song.title, 22, 0xFFFFFFFF, true), matchWrap());
        TextView type = text(formatType(song.type), 15, color(R.color.theater_gold), false);
        type.setPadding(0, dp(2), 0, dp(10));
        root.addView(type, matchWrap());

        String videoId = youtubeVideoId(song.youtubeUrl);
        if (videoId != null) {
            WebView player = new WebView(this);
            activePlayer = player;
            player.setBackgroundColor(0xFF000000);
            player.getSettings().setJavaScriptEnabled(true);
            player.getSettings().setDomStorageEnabled(true);
            player.setWebChromeClient(new WebChromeClient());
            player.setWebViewClient(new WebViewClient());
            player.loadDataWithBaseURL("https://www.youtube-nocookie.com/",
                    "<!doctype html><html><head><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><style>html,body{height:100%;margin:0;background:#000}iframe{width:100%;height:100%;border:0}</style></head>"
                            + "<body><iframe "
                            + "src=\"https://www.youtube-nocookie.com/embed/" + videoId
                            + "?playsinline=1\" title=\"YouTube video player\" frameborder=\"0\" "
                            + "allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share\" "
                            + "allowfullscreen></iframe></body></html>", "text/html", "UTF-8", null);
            MaterialCardView playerFrame = new MaterialCardView(this);
            playerFrame.setCardBackgroundColor(color(R.color.theater_background_dark));
            playerFrame.setRadius(dp(10));
            playerFrame.setStrokeColor(color(R.color.theater_gold));
            playerFrame.setStrokeWidth(dp(1));
            player.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            playerFrame.addView(player);
            root.addView(playerFrame, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 0.38f));
        } else {
            TextView unavailable = text("No hay un vídeo disponible para esta canción.",
                    14, color(R.color.theater_lyric_inactive), false);
            unavailable.setPadding(0, 0, 0, dp(12));
            root.addView(unavailable, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 0.38f));
        }

        ScrollView lyricsScroll = new ScrollView(this);
        lyricsScroll.setBackgroundColor(color(R.color.theater_background_dark));
        lyricsScroll.setFillViewport(true);
        TextView lyrics = text(song.lyrics, 16, color(R.color.theater_lyric_inactive), false);
        lyrics.setGravity(Gravity.CENTER_HORIZONTAL);
        lyrics.setLineSpacing(dp(4), 1f);
        lyrics.setPadding(0, dp(4), 0, dp(20));
        lyricsScroll.addView(lyrics);
        root.addView(lyricsScroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 0.62f));
        setContentView(root);
        applySystemInsets(root, 16, 10, 8);
    }

    private void applySystemInsets(View view, int horizontalPadding, int topPadding, int bottomPadding) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (target, windowInsets) -> {
            Insets safeInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            target.setPadding(
                    dp(horizontalPadding) + safeInsets.left,
                    dp(topPadding) + safeInsets.top,
                    dp(horizontalPadding) + safeInsets.right,
                    dp(bottomPadding) + safeInsets.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(view);
    }

    private void releaseSongPlayer() {
        if (activePlayer == null) return;
        activePlayer.stopLoading();
        if (activePlayer.getParent() instanceof ViewGroup) {
            ((ViewGroup) activePlayer.getParent()).removeView(activePlayer);
        }
        activePlayer.destroy();
        activePlayer = null;
    }

    private String youtubeVideoId(String url) {
        if (url == null || url.trim().isEmpty()) return null;
        Uri uri = Uri.parse(url.trim());
        String host = uri.getHost();
        if (host == null) return null;
        String id = null;
        if (host.equalsIgnoreCase("youtu.be") || host.endsWith(".youtu.be")) {
            id = uri.getLastPathSegment();
        } else if (host.equalsIgnoreCase("youtube.com") || host.endsWith(".youtube.com")) {
            if ("/watch".equals(uri.getPath())) id = uri.getQueryParameter("v");
            else if (uri.getPath() != null && uri.getPath().startsWith("/embed/")) {
                id = uri.getPath().substring("/embed/".length()).split("/")[0];
            }
        }
        return id != null && id.matches("[A-Za-z0-9_-]{11}") ? id : null;
    }

    private String formatType(String type) {
        switch (type) {
            case "PRESENTACION": return "Presentación";
            case "PASODOBLE": return "Pasodobles";
            case "POPURRI": return "Popurrí";
            default: return type;
        }
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int color(int colorResource) {
        return getResources().getColor(colorResource, getTheme());
    }

    @SuppressWarnings("deprecation")
    private void setStatusBarColorCompat(int color) {
        getWindow().setStatusBarColor(color);
    }

    private void setSongBackHandling(boolean enabled) {
        if (songBackCallback != null) {
            songBackCallback.remove();
            songBackCallback = null;
        }
        if (enabled) {
            songBackCallback = new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    if (readingSong && activePerformance != null) showSongs(activePerformance);
                }
            };
            getOnBackPressedDispatcher().addCallback(this, songBackCallback);
        }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        setSongBackHandling(false);
        releaseSongPlayer();
        super.onDestroy();
        databaseExecutor.shutdown();
    }

}
