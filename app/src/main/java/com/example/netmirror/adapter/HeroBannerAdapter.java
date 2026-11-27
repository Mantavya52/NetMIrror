package com.example.netmirror.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.netmirror.R;
import com.example.netmirror.databinding.ItemHeroBannerBinding;
import com.example.netmirror.model.MediaItem;

import java.util.ArrayList;
import java.util.List;


/**
 * Adapter for the Home screen ViewPager2 Hero Banner slider.
 */
public class HeroBannerAdapter extends RecyclerView.Adapter<HeroBannerAdapter.HeroViewHolder> {
    public interface OnItemClickListener {
        void onItemClick(MediaItem item);
    }

    private final List<MediaItem> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public HeroBannerAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<MediaItem> newItems) {
        items.clear();
        if (newItems != null) {
            // Show top 5 trending items in the hero slider
            items.addAll(newItems.subList(0, Math.min(5, newItems.size())));
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HeroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHeroBannerBinding binding = ItemHeroBannerBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new HeroViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HeroViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class HeroViewHolder extends RecyclerView.ViewHolder {
        private final ItemHeroBannerBinding binding;

        HeroViewHolder(ItemHeroBannerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(MediaItem item) {
            binding.setItem(item);
            binding.executePendingBindings();
            Glide.with(binding.ivHeroBackdrop.getContext())
                    .load(item.getFullBackdropUrl())
                    .placeholder(R.color.surface_dark)
                    .into(binding.ivHeroBackdrop);
            binding.getRoot().setOnClickListener(v -> listener.onItemClick(item));
            binding.btnWatchNow.setOnClickListener(v -> listener.onItemClick(item));
        }
    }
}
