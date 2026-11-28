package com.example.netmirror.ui.watchlist;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.netmirror.R;
import com.example.netmirror.adapter.MediaAdapter;
import com.example.netmirror.databinding.FragmentWatchlistBinding;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.ui.detail.DetailActivity;
import com.example.netmirror.util.ThemeHelper;
import com.example.netmirror.viewmodel.WatchlistViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.color.MaterialColors;

public class WatchlistFragment extends Fragment {
    private FragmentWatchlistBinding binding;
    private WatchlistViewModel viewModel;
    private MediaAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentWatchlistBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(WatchlistViewModel.class);

        setupFilterChips();

        adapter = new MediaAdapter(this::onMediaSelected);
        binding.rvWatchlist.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvWatchlist.setAdapter(adapter);

        viewModel.getWatchlistItems().observe(getViewLifecycleOwner(), items -> {
            adapter.submitList(items);
            boolean isEmpty = items == null || items.isEmpty();
            binding.tvEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.rvWatchlist.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });
    }

    private void setupFilterChips() {
        Chip allChip = buildFilterChip(getString(R.string.watchlist_filter_all), null);
        allChip.setChecked(true);
        binding.chipGroupFilter.addView(allChip);
        binding.chipGroupFilter.addView(buildFilterChip(getString(R.string.watchlist_filter_movies), "movie"));
        binding.chipGroupFilter.addView(buildFilterChip(getString(R.string.watchlist_filter_tv), "tv"));
    }

    private Chip buildFilterChip(String label, @Nullable String mediaType) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);

        int accent = ThemeHelper.resolveColor(requireContext(), androidx.appcompat.R.attr.colorPrimary);
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };
        int unselectedBg = MaterialColors.getColor(
                chip, com.google.android.material.R.attr.colorSurfaceVariant);
        int unselectedText = MaterialColors.getColor(
                chip, com.google.android.material.R.attr.colorOnSurface);
        int onPrimary = ThemeHelper.resolveColor(requireContext(), com.google.android.material.R.attr.colorOnPrimary);

        chip.setChipBackgroundColor(new ColorStateList(states, new int[]{accent, unselectedBg}));
        chip.setTextColor(new ColorStateList(states, new int[]{onPrimary, unselectedText}));
        chip.setChipStrokeWidth(0f);

        chip.setOnClickListener(v -> viewModel.setFilter(mediaType));
        return chip;
    }

    private void onMediaSelected(MediaItem item) {
        startActivity(DetailActivity.newIntent(requireContext(), item));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}