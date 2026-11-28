package com.example.netmirror.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror.R;
import com.example.netmirror.databinding.ItemGenreCardBinding;
import com.example.netmirror.model.GenreOption;
import com.example.netmirror.util.PreferenceOptionsProvider;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 2-column grid adapter for selecting favourite genres during onboarding.
 */
public class GenreGridAdapter extends RecyclerView.Adapter<GenreGridAdapter.GenreViewHolder> {

    public interface OnGenreClickListener {
        void onGenreClicked(GenreOption genre);
    }

    private final List<GenreOption> genres;
    private final OnGenreClickListener listener;
    private Set<Integer> selectedIds = new HashSet<>();

    public GenreGridAdapter(List<GenreOption> genres, OnGenreClickListener listener) {
        this.genres = genres;
        this.listener = listener;
    }

    public void setSelectedIds(Set<Integer> selectedIds) {
        this.selectedIds = selectedIds != null ? new HashSet<>(selectedIds) : new HashSet<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GenreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGenreCardBinding binding = ItemGenreCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new GenreViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GenreViewHolder holder, int position) {
        GenreOption option = genres.get(position);
        boolean isSelected = selectedIds.contains(option.getMovieGenreId());
        holder.bind(option, isSelected, listener);
    }

    @Override
    public int getItemCount() {
        return genres.size();
    }

    static class GenreViewHolder extends RecyclerView.ViewHolder {
        private final ItemGenreCardBinding binding;

        GenreViewHolder(ItemGenreCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(GenreOption option, boolean isSelected, OnGenreClickListener listener) {
            Context ctx = binding.getRoot().getContext();
            binding.tvGenreName.setText(PreferenceOptionsProvider.getLocalizedGenreName(
                    ctx, option.getMovieGenreId(), option.getName()));
            binding.ivGenreIcon.setImageResource(option.getIconResId());

            int accentColor = resolveThemeColor(ctx, androidx.appcompat.R.attr.colorPrimary);
            int onPrimaryColor = resolveThemeColor(ctx, com.google.android.material.R.attr.colorOnPrimary);
            int surfaceColor = resolveThemeColor(ctx, com.google.android.material.R.attr.colorSurface);
            int surfaceVariantColor = resolveThemeColor(ctx, com.google.android.material.R.attr.colorSurfaceVariant);
            int onSurfaceColor = resolveThemeColor(ctx, com.google.android.material.R.attr.colorOnSurface);
            int onSurfaceVariantColor = resolveThemeColor(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant);

            if (isSelected) {
                binding.cardGenre.setStrokeColor(accentColor);
                binding.cardGenre.setCardBackgroundColor(accentColor);
                binding.tvGenreName.setTextColor(onPrimaryColor);
                binding.ivGenreIcon.setImageTintList(ColorStateList.valueOf(onPrimaryColor));
            } else {
                binding.cardGenre.setStrokeColor(surfaceVariantColor);
                binding.cardGenre.setCardBackgroundColor(surfaceColor);
                binding.tvGenreName.setTextColor(onSurfaceColor);
                binding.ivGenreIcon.setImageTintList(ColorStateList.valueOf(onSurfaceVariantColor));
            }

            binding.cardGenre.setOnClickListener(v -> listener.onGenreClicked(option));
        }

        private int resolveThemeColor(Context context, int attr) {
            TypedValue typedValue = new TypedValue();
            context.getTheme().resolveAttribute(attr, typedValue, true);
            return typedValue.data;
        }
    }
}
