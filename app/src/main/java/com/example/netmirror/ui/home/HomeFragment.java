package com.example.netmirror.ui.home;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.netmirror.R;
import com.example.netmirror.adapter.HeroBannerAdapter;
import com.example.netmirror.adapter.MediaAdapter;
import com.example.netmirror.databinding.FragmentHomeBinding;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.ui.detail.DetailActivity;
import com.example.netmirror.util.StateOverlayHelper;
import com.example.netmirror.util.ThemeHelper;
import com.example.netmirror.viewmodel.HomeViewModel;

import java.util.List;

/**
 * Displays the combined Movies & Web Series Home discovery screen with personalized rails.
 */
public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private HeroBannerAdapter heroAdapter;
    private MediaAdapter trendingAdapter;
    private MediaAdapter popularAdapter;
    private MediaAdapter recMoviesAdapter;
    private MediaAdapter recTvAdapter;
    private MediaAdapter favGenresAdapter;
    private MediaAdapter popularRegionAdapter;
    private MediaAdapter trendingLanguagesAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        setupHeroBanner();
        setupCarousels();
        observeData();

        binding.btnSearch.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new com.example.netmirror.ui.search.SearchFragment())
                        .addToBackStack(null)
                        .commit());

        boolean isDarkActive = ThemeHelper.isDarkActive(requireContext());
        binding.btnTheme.setImageResource(isDarkActive ? R.drawable.ic_light_mode : R.drawable.ic_dark_mode);
        binding.btnTheme.setOnClickListener(v -> {
            String nextTheme = isDarkActive ? ThemeHelper.THEME_LIGHT : ThemeHelper.THEME_DARK;
            ThemeHelper.selectTheme(requireActivity(), nextTheme);
        });
    }

    public void refreshHomeData() {
        if (viewModel != null) {
            viewModel.loadHomeData();
        }
    }

    private void setupHeroBanner() {
        heroAdapter = new HeroBannerAdapter(this::onMediaSelected);
        binding.viewPagerHero.setAdapter(heroAdapter);
        binding.viewPagerHero.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDots(position, heroAdapter.getItemCount());
            }
        });
    }

    private void setupCarousels() {
        trendingAdapter = createHorizontalList(binding.rvTrending);
        popularAdapter = createHorizontalList(binding.rvPopular);
        recMoviesAdapter = createHorizontalList(binding.rvRecMovies);
        recTvAdapter = createHorizontalList(binding.rvRecTv);
        favGenresAdapter = createHorizontalList(binding.rvFavGenres);
        popularRegionAdapter = createHorizontalList(binding.rvPopularRegion);
        trendingLanguagesAdapter = createHorizontalList(binding.rvTrendingLanguages);
    }

    private MediaAdapter createHorizontalList(RecyclerView recyclerView) {
        MediaAdapter adapter = new MediaAdapter(this::onMediaSelected);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerView.setAdapter(adapter);
        return adapter;
    }

    private void observeData() {
        viewModel.getTrendingMovies().observe(getViewLifecycleOwner(), list -> {
            heroAdapter.submitList(list);
            trendingAdapter.submitList(list);
            updateDots(0, heroAdapter.getItemCount());
        });
        viewModel.getPopularMovies().observe(getViewLifecycleOwner(), popularAdapter::submitList);

        observeSection(viewModel.getRecommendedMovies(), recMoviesAdapter,
                binding.tvRecMoviesHeader, binding.rvRecMovies);
        observeSection(viewModel.getRecommendedTv(), recTvAdapter,
                binding.tvRecTvHeader, binding.rvRecTv);
        observeSection(viewModel.getFavouriteGenreMovies(), favGenresAdapter,
                binding.tvFavGenresHeader, binding.rvFavGenres);
        observeSection(viewModel.getPopularInRegion(), popularRegionAdapter,
                binding.tvPopularRegionHeader, binding.rvPopularRegion);
        observeSection(viewModel.getTrendingInLanguages(), trendingLanguagesAdapter,
                binding.tvTrendingLanguagesHeader, binding.rvTrendingLanguages);

        viewModel.getUiState().observe(getViewLifecycleOwner(), state ->
                StateOverlayHelper.bind(binding.stateOverlay, state, viewModel::loadHomeData));
    }

    private void observeSection(LiveData<List<MediaItem>> liveData, MediaAdapter adapter,
                                TextView header, RecyclerView recyclerView) {
        liveData.observe(getViewLifecycleOwner(), list -> {
            boolean hasItems = list != null && !list.isEmpty();
            header.setVisibility(hasItems ? View.VISIBLE : View.GONE);
            recyclerView.setVisibility(hasItems ? View.VISIBLE : View.GONE);
            if (hasItems) {
                adapter.submitList(list);
            }
        });
    }

    private void updateDots(int activeIndex, int count) {
        binding.layoutDots.removeAllViews();
        for (int i = 0; i < count; i++) {
            ImageView dot = new ImageView(requireContext());
            dot.setImageResource(i == activeIndex ? R.drawable.bg_dot_active : R.drawable.bg_dot_inactive);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(6, 0, 6, 0);
            binding.layoutDots.addView(dot, params);
        }
    }

    private void onMediaSelected(MediaItem item) {
        startActivity(DetailActivity.newIntent(requireContext(), item));
        Log.d("HomeFragment", "to Detail Activity: ");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
