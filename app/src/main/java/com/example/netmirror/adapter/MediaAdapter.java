package com.example.netmirror.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.databinding.ViewDataBinding;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.netmirror.BR;
import com.example.netmirror.R;
import com.example.netmirror.databinding.ItemMediaPosterBinding;
import com.example.netmirror.databinding.ItemMediaPosterGridBinding;
import com.example.netmirror.model.MediaItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable RecyclerView Adapter for movie/series poster carousels and grids.
 */
public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.MediaViewHolder> {
    public interface OnMediaClickListener {
        void onMediaClick(MediaItem item);
    }

    private final List<MediaItem> items = new ArrayList<>();
    private final OnMediaClickListener listener;
    private final boolean isGrid;

    public MediaAdapter(OnMediaClickListener listener) {
        this(listener, false);
    }

    public MediaAdapter(OnMediaClickListener listener, boolean isGrid) {
        this.listener = listener;
        this.isGrid = isGrid;
    }

    public void submitList(List<MediaItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (isGrid) {
            ItemMediaPosterGridBinding binding = ItemMediaPosterGridBinding.inflate(inflater, parent, false);
            return new MediaViewHolder(binding);
        }
        ItemMediaPosterBinding binding = ItemMediaPosterBinding.inflate(inflater, parent, false);
        return new MediaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class MediaViewHolder extends RecyclerView.ViewHolder {
        private final ViewDataBinding binding;
        private final ImageView ivPoster;

        MediaViewHolder(ItemMediaPosterBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.ivPoster = binding.ivPoster;
        }

        MediaViewHolder(ItemMediaPosterGridBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.ivPoster = binding.ivPoster;
        }

        void bind(MediaItem item) {
            binding.setVariable(BR.item, item);
            binding.executePendingBindings();
            Glide.with(ivPoster.getContext())
                    .load(item.getFullPosterUrl())
                    .placeholder(R.color.surface_dark)
                    .into(ivPoster);
            binding.getRoot().setOnClickListener(v -> listener.onMediaClick(item));
        }
    }
}
