package com.example.netmirror.ui.tv;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.netmirror.adapter.MediaAdapter;
import com.example.netmirror.databinding.FragmentTvShowsBinding;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.ui.detail.DetailActivity;
import com.example.netmirror.util.GenreChipHelper;
import com.example.netmirror.util.StateOverlayHelper;
import com.example.netmirror.viewmodel.TvShowsViewModel;

public class TvShowsFragment extends Fragment {
    private static final int GRID_SPAN_COUNT = 3;

    private FragmentTvShowsBinding binding;
    private TvShowsViewModel viewModel;
    private MediaAdapter discoverAdapter;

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

        discoverAdapter = new MediaAdapter(this::onMediaSelected, true);
        binding.rvDiscoverTv.setLayoutManager(new GridLayoutManager(requireContext(), GRID_SPAN_COUNT));
        binding.rvDiscoverTv.setAdapter(discoverAdapter);

        GenreChipHelper.populateGenreChips(
                binding.chipGroupGenres,
                true,
                viewModel.getSelectedGenreId(),
                genreId -> {
                    viewModel.filterByGenre(genreId);
                    binding.rvDiscoverTv.scrollToPosition(0);
                });

        viewModel.getDiscoverTv().observe(getViewLifecycleOwner(), discoverAdapter::submitList);
        viewModel.getUiState().observe(getViewLifecycleOwner(), state ->
                StateOverlayHelper.bind(binding.stateOverlay, state, viewModel::retry));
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
