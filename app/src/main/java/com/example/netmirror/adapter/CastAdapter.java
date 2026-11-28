package com.example.netmirror.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.netmirror.R;
import com.example.netmirror.model.CastMember;

import java.util.ArrayList;
import java.util.List;

public class CastAdapter extends RecyclerView.Adapter<CastAdapter.CastViewHolder> {
    private final List<CastMember> items = new ArrayList<>();

    public void submitList(List<CastMember> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cast_member, parent, false);
        return new CastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CastViewHolder holder, int position) {
        CastMember member = items.get(position);
        holder.tvName.setText(member.getName());
        holder.tvCharacter.setText(member.getCharacter());

        String profileUrl = member.getFullProfileUrl();
        if (profileUrl != null) {
            Glide.with(holder.ivProfile)
                    .load(profileUrl)
                    .placeholder(R.drawable.ic_profile)
                    .centerCrop()
                    .into(holder.ivProfile);
        } else {
            holder.ivProfile.setImageResource(R.drawable.ic_profile);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CastViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProfile;
        final TextView tvName;
        final TextView tvCharacter;

        CastViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProfile = itemView.findViewById(R.id.iv_profile);
            tvName = itemView.findViewById(R.id.tv_actor_name);
            tvCharacter = itemView.findViewById(R.id.tv_character);
        }
    }
}