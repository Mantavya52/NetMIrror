package com.example.netmirror.ui.detail;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.netmirror.R;
import com.example.netmirror.adapter.CastAdapter;
import com.example.netmirror.adapter.MediaAdapter;
import com.example.netmirror.databinding.ActivityDetailBinding;
import com.example.netmirror.model.MediaDetail;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.util.StateOverlayHelper;
import com.example.netmirror.util.ThemeHelper;
import com.example.netmirror.viewmodel.DetailViewModel;

public class DetailActivity extends AppCompatActivity {
    public static final String EXTRA_MEDIA_ID = "extra_media_id";
    public static final String EXTRA_MEDIA_TYPE = "extra_media_type";

    private ActivityDetailBinding binding;
    private DetailViewModel viewModel;
    private CastAdapter castAdapter;
    private MediaAdapter similarAdapter;
    private String currentTrailerKey;
    private String currentTitle = "NetMirror";
    private int mediaId;
    private String mediaType;
    private MediaDetail currentDetail;
    private boolean inWatchlist = false;

    public static Intent newIntent(Context context, MediaItem item) {
        Intent intent = new Intent(context, DetailActivity.class);
        intent.putExtra(EXTRA_MEDIA_ID, item.getId());
        intent.putExtra(EXTRA_MEDIA_TYPE, item.getMediaType());
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this);
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = DataBindingUtil.setContentView(this, R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        mediaId = getIntent().getIntExtra(EXTRA_MEDIA_ID, -1);
        mediaType = getIntent().getStringExtra(EXTRA_MEDIA_TYPE);
        if (mediaType == null) mediaType = "movie";

        binding.btnBack.setOnClickListener(v -> finish());

        castAdapter = new CastAdapter();
        binding.rvCast.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.rvCast.setAdapter(castAdapter);

        similarAdapter = new MediaAdapter(item -> startActivity(newIntent(this, item)));
        binding.rvSimilar.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.rvSimilar.setAdapter(similarAdapter);

        binding.btnTrailer.setOnClickListener(v -> {
            if (currentTrailerKey != null && !currentTrailerKey.isEmpty()) {
                Intent yt = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.youtube.com/watch?v=" + currentTrailerKey));
                startActivity(yt);
            } else {
                Toast.makeText(this, R.string.detail_no_trailer, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnShare.setOnClickListener(v -> {
            String url = "https://www.themoviedb.org/" + mediaType + "/" + mediaId;
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, currentTitle + " — " + url);
            startActivity(Intent.createChooser(share, getString(R.string.detail_share)));
        });

        binding.btnWatchlist.setOnClickListener(v -> {
            if (currentDetail == null) return;
            viewModel.toggleWatchlist(currentDetail, mediaType);
            Toast.makeText(
                    this,
                    inWatchlist ? R.string.detail_removed_watchlist : R.string.detail_added_watchlist,
                    Toast.LENGTH_SHORT
            ).show();
        });

        viewModel = new ViewModelProvider(this).get(DetailViewModel.class);
        observeData();
        if (mediaId != -1) {
            viewModel.load(mediaId, mediaType);
        }
    }

    private void observeData() {
        viewModel.getDetail().observe(this, detail -> {
            if (detail == null) return;
            currentDetail = detail;
            currentTitle = detail.getDisplayTitle();
            binding.tvTitle.setText(currentTitle);
            binding.tvOverview.setText(detail.getOverview());
            binding.tvGenres.setText(detail.getFormattedGenres());

            boolean isMovie = !"tv".equals(mediaType);
            String year = detail.getReleaseYear();
            String duration = detail.getFormattedDurationOrSeasons(isMovie);
            StringBuilder meta = new StringBuilder(detail.getFormattedRating());
            if (!year.isEmpty()) meta.append("  •  ").append(year);
            if (!duration.isEmpty()) meta.append("  •  ").append(duration);
            binding.tvMeta.setText(meta.toString());

            Glide.with(this)
                    .load(detail.getFullBackdropUrl())
                    .centerCrop()
                    .into(binding.ivBackdrop);
        });

        viewModel.getCast().observe(this, cast -> {
            boolean hasCast = cast != null && !cast.isEmpty();
            binding.tvCastHeader.setVisibility(hasCast ? View.VISIBLE : View.GONE);
            binding.rvCast.setVisibility(hasCast ? View.VISIBLE : View.GONE);
            castAdapter.submitList(cast);
        });

        viewModel.getTrailerKey().observe(this, key -> currentTrailerKey = key);

        viewModel.getSimilar().observe(this, list -> {
            boolean hasSimilar = list != null && !list.isEmpty();
            binding.tvSimilarHeader.setVisibility(hasSimilar ? View.VISIBLE : View.GONE);
            binding.rvSimilar.setVisibility(hasSimilar ? View.VISIBLE : View.GONE);
            similarAdapter.submitList(list);
        });

        viewModel.isInWatchlist(mediaId, mediaType).observe(this, saved -> {
            inWatchlist = Boolean.TRUE.equals(saved);
            binding.btnWatchlist.setText(inWatchlist ? R.string.detail_in_watchlist : R.string.detail_add_watchlist);
            binding.btnWatchlist.setIconResource(inWatchlist ? R.drawable.ic_check : R.drawable.ic_add);
        });

        viewModel.getUiState().observe(this, state ->
                StateOverlayHelper.bind(binding.stateOverlay, state, () -> viewModel.load(mediaId, mediaType)));
    }
}