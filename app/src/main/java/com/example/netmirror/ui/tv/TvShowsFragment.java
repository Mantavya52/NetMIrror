package com.example.netmirror.ui.tv;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror.R;
import com.example.netmirror.adapter.MediaAdapter;
import com.example.netmirror.databinding.FragmentTvShowsBinding;
import com.example.netmirror.model.GenreOption;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.ui.detail.DetailActivity;
import com.example.netmirror.util.PreferenceOptionsProvider;
import com.example.netmirror.util.StateOverlayHelper;
import com.example.netmirror.viewmodel.TvShowsViewModel;
import com.google.android.material.chip.Chip;

public class TvShowsFragment extends Fragment {
    private FragmentTvShowsBinding binding;
    private TvShowsViewModel viewModel;
    private MediaAdapter discoverAdapter;
    private MediaAdapter trendingAdapter;
    private MediaAdapter popularAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTvShowsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(TvShowsViewModel.class);

        setupGenreChips();
        discoverAdapter = createHorizontalList(binding.rvDiscoverTv);
        trendingAdapter = createHorizontalList(binding.rvTrendingTv);
        popularAdapter = createHorizontalList(binding.rvPopularTv);

        viewModel.getDiscoverTv().observe(getViewLifecycleOwner(), discoverAdapter::submitList);
        viewModel.getTrendingTv().observe(getViewLifecycleOwner(), trendingAdapter::submitList);
        viewModel.getPopularTv().observe(getViewLifecycleOwner(), popularAdapter::submitList);
        viewModel.getUiState().observe(getViewLifecycleOwner(), state ->
                StateOverlayHelper.bind(binding.stateOverlay, state, viewModel::retry));
    }

    private void setupGenreChips() {
        Chip allChip = buildFilterChip(getString(R.string.filter_all_genres), null);
        allChip.setChecked(true);
        binding.chipGroupGenres.addView(allChip);

        for (GenreOption genre : PreferenceOptionsProvider.getGenres()) {
            Chip chip = buildFilterChip(genre.getName(), genre.getTvGenreId());
            binding.chipGroupGenres.addView(chip);
        }
    }

    private Chip buildFilterChip(String label, @Nullable Integer tvGenreId) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);

        int red = ContextCompat.getColor(requireContext(), R.color.nmirror_red);
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };
        int unselectedBg = com.google.android.material.color.MaterialColors.getColor(
                chip, com.google.android.material.R.attr.colorSurfaceVariant);
        int unselectedText = com.google.android.material.color.MaterialColors.getColor(
                chip, com.google.android.material.R.attr.colorOnSurface);
        int white = ContextCompat.getColor(requireContext(), R.color.text_primary_dark);

        chip.setChipBackgroundColor(new ColorStateList(states, new int[]{red, unselectedBg}));
        chip.setTextColor(new ColorStateList(states, new int[]{white, unselectedText}));
        chip.setChipStrokeWidth(0f);

        chip.setOnClickListener(v -> viewModel.filterByGenre(tvGenreId));
        return chip;
    }

    private MediaAdapter createHorizontalList(RecyclerView recyclerView) {
        MediaAdapter adapter = new MediaAdapter(this::onMediaSelected);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerView.setAdapter(adapter);
        return adapter;
    }

    private void onMediaSelected(MediaItem item) {
        startActivity(DetailActivity.newIntent(requireContext(), item));
        Log.d("TvShowsFragment", "to Detail Activity: ");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}