package com.example.netmirror.ui.search;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.netmirror.R;
import com.example.netmirror.adapter.MediaAdapter;
import com.example.netmirror.databinding.FragmentSearchBinding;
import com.example.netmirror.model.MediaItem;
import com.example.netmirror.ui.detail.DetailActivity;
import com.example.netmirror.util.StateOverlayHelper;
import com.example.netmirror.viewmodel.SearchViewModel;

public class SearchFragment extends Fragment {
    private FragmentSearchBinding binding;
    private SearchViewModel viewModel;
    private MediaAdapter adapter;
    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingSearch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        adapter = new MediaAdapter(this::onMediaSelected);
        binding.rvSearchResults.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvSearchResults.setAdapter(adapter);

        binding.btnBack.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (pendingSearch != null) {
                    debounceHandler.removeCallbacks(pendingSearch);
                }
                String query = s.toString().trim();
                pendingSearch = () -> viewModel.search(query);
                debounceHandler.postDelayed(pendingSearch, 400);
            }
        });

        viewModel.getSearchResults().observe(getViewLifecycleOwner(), results -> {
            adapter.submitList(results);
            String query = binding.etSearch.getText() != null
                    ? binding.etSearch.getText().toString().trim() : "";

            if (query.isEmpty()) {
                binding.tvEmptyState.setText(R.string.search_empty_prompt);
                binding.tvEmptyState.setVisibility(View.VISIBLE);
            } else if (results == null || results.isEmpty()) {
                binding.tvEmptyState.setText(R.string.search_no_results);
                binding.tvEmptyState.setVisibility(View.VISIBLE);
            } else {
                binding.tvEmptyState.setVisibility(View.GONE);
            }
        });

        viewModel.getUiState().observe(getViewLifecycleOwner(), state ->
                StateOverlayHelper.bind(binding.stateOverlay, state, viewModel::retry));
    }

    private void onMediaSelected(MediaItem item) {
        startActivity(DetailActivity.newIntent(requireContext(), item));
        Log.d("SearchFragment", "to Detail Activity: ");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pendingSearch != null) {
            debounceHandler.removeCallbacks(pendingSearch);
        }
        binding = null;
    }
}