package com.example.netmirror.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.netmirror.R;
import com.example.netmirror.databinding.ItemMediaPosterBinding;
import com.example.netmirror.model.MediaItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable RecyclerView Adapter for horizontal movie/series poster carousels.
 */
public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.MediaViewHolder> {
    public interface OnMediaClickListener {
        void onMediaClick(MediaItem item);
    }
    private final List<MediaItem> items = new ArrayList<>();
    private final OnMediaClickListener listener;
    public MediaAdapter(OnMediaClickListener listener) {
        this.listener = listener;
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
        ItemMediaPosterBinding binding = ItemMediaPosterBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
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
        private final ItemMediaPosterBinding binding;
        MediaViewHolder(ItemMediaPosterBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        void bind(MediaItem item) {
            binding.setItem(item);
            binding.executePendingBindings();
            Glide.with(binding.ivPoster.getContext())
                    .load(item.getFullPosterUrl())
                    .placeholder(R.color.surface_dark)
                    .into(binding.ivPoster);
            binding.getRoot().setOnClickListener(v -> listener.onMediaClick(item));
        }
    }
}
