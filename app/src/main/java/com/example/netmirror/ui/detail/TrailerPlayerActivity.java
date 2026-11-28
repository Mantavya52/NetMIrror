package com.example.netmirror.ui.detail;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.databinding.DataBindingUtil;

import com.example.netmirror.R;
import com.example.netmirror.databinding.ActivityTrailerPlayerBinding;
import com.example.netmirror.util.ThemeHelper;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.FullscreenListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;

public class TrailerPlayerActivity extends AppCompatActivity {
    public static final String EXTRA_VIDEO_KEY = "extra_video_key";
    public static final String EXTRA_TITLE = "extra_title";

    private ActivityTrailerPlayerBinding binding;
    private String videoKey;
    private YouTubePlayer activePlayer;
    private boolean isFullscreen = false;
    private Function0<Unit> exitFullscreenAction;

    public static Intent newIntent(Context context, String videoKey, String title) {
        Intent intent = new Intent(context, TrailerPlayerActivity.class);
        intent.putExtra(EXTRA_VIDEO_KEY, videoKey);
        intent.putExtra(EXTRA_TITLE, title);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this);
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());

        binding = DataBindingUtil.setContentView(this, R.layout.activity_trailer_player);
        configureSystemBars();

        videoKey = getIntent().getStringExtra(EXTRA_VIDEO_KEY);
        if (videoKey == null || videoKey.trim().isEmpty()) {
            Toast.makeText(this, R.string.detail_no_trailer, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        binding.tvTitle.setText(title != null && !title.isEmpty() ? title : getString(R.string.detail_watch_trailer));
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnRetry.setOnClickListener(v -> retryPlayback());
        binding.btnOpenYoutube.setOnClickListener(v -> openExternally());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isFullscreen && exitFullscreenAction != null) {
                    exitFullscreenAction.invoke();
                } else {
                    finish();
                }
            }
        });

        setupPlayer();
    }

    private void configureSystemBars() {
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(false);
            controller.setAppearanceLightNavigationBars(false);
            controller.setSystemBarsBehavior(
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.playerContent, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    private void setupPlayer() {
        getLifecycle().addObserver(binding.youtubePlayerView);

        binding.youtubePlayerView.addFullscreenListener(new FullscreenListener() {
            @Override
            public void onEnterFullscreen(@NonNull View fullscreenView, @NonNull Function0<Unit> exitFullscreen) {
                isFullscreen = true;
                exitFullscreenAction = exitFullscreen;
                binding.playerContent.setVisibility(View.GONE);
                binding.fullscreenViewContainer.setVisibility(View.VISIBLE);
                binding.fullscreenViewContainer.removeAllViews();
                binding.fullscreenViewContainer.addView(fullscreenView);
                setSystemBarsVisible(false);
            }

            @Override
            public void onExitFullscreen() {
                isFullscreen = false;
                exitFullscreenAction = null;
                binding.fullscreenViewContainer.removeAllViews();
                binding.fullscreenViewContainer.setVisibility(View.GONE);
                binding.playerContent.setVisibility(View.VISIBLE);
                setSystemBarsVisible(true);
            }
        });

        IFramePlayerOptions options = new IFramePlayerOptions.Builder(this)
                .controls(1)
                .rel(0)
                .fullscreen(1)
                .build();

        binding.youtubePlayerView.initialize(new AbstractYouTubePlayerListener() {
            @Override
            public void onReady(@NonNull YouTubePlayer youTubePlayer) {
                activePlayer = youTubePlayer;
                binding.progressLoading.setVisibility(View.GONE);
                binding.errorContainer.setVisibility(View.GONE);
                binding.youtubePlayerView.setVisibility(View.VISIBLE);
                youTubePlayer.loadVideo(videoKey, 0f);
            }

            @Override
            public void onError(@NonNull YouTubePlayer youTubePlayer, @NonNull PlayerConstants.PlayerError error) {
                binding.progressLoading.setVisibility(View.GONE);
                binding.youtubePlayerView.setVisibility(View.GONE);
                binding.errorContainer.setVisibility(View.VISIBLE);
            }
        }, options);
    }

    private void retryPlayback() {
        binding.errorContainer.setVisibility(View.GONE);
        binding.youtubePlayerView.setVisibility(View.VISIBLE);
        binding.progressLoading.setVisibility(View.VISIBLE);
        if (activePlayer != null) {
            activePlayer.loadVideo(videoKey, 0f);
            binding.progressLoading.setVisibility(View.GONE);
        }
    }

    private void openExternally() {
        Intent yt = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/watch?v=" + videoKey));
        startActivity(yt);
    }

    private void setSystemBarsVisible(boolean visible) {
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (controller == null) return;
        if (visible) {
            controller.show(WindowInsetsCompat.Type.systemBars());
        } else {
            controller.hide(WindowInsetsCompat.Type.systemBars());
        }
    }
}
