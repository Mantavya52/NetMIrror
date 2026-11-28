package com.example.netmirror.ui.movies;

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
import com.example.netmirror.databinding.FragmentMoviesBinding;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.ui.detail.DetailActivity;
import com.example.netmirror.util.GenreChipHelper;
import com.example.netmirror.util.StateOverlayHelper;
import com.example.netmirror.viewmodel.MoviesViewModel;

public class MoviesFragment extends Fragment {
    private static final int GRID_SPAN_COUNT = 3;

    private FragmentMoviesBinding binding;
    private MoviesViewModel viewModel;
    private MediaAdapter discoverAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMoviesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MoviesViewModel.class);

        discoverAdapter = new MediaAdapter(this::onMediaSelected, true);
        binding.rvDiscoverMovies.setLayoutManager(new GridLayoutManager(requireContext(), GRID_SPAN_COUNT));
        binding.rvDiscoverMovies.setAdapter(discoverAdapter);

        GenreChipHelper.populateGenreChips(
                binding.chipGroupGenres,
                false,
                viewModel.getSelectedGenreId(),
                genreId -> {
                    viewModel.filterByGenre(genreId);
                    binding.rvDiscoverMovies.scrollToPosition(0);
                });

        viewModel.getDiscoverMovies().observe(getViewLifecycleOwner(), discoverAdapter::submitList);
        viewModel.getUiState().observe(getViewLifecycleOwner(), state ->
                StateOverlayHelper.bind(binding.stateOverlay, state, viewModel::retry));
    }

    private void onMediaSelected(MediaItem item) {
        startActivity(DetailActivity.newIntent(requireContext(), item));
        Log.d("MoviesFragment", "to Detail Activity: ");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
