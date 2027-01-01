package com.tungsten.fcl.activity;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tungsten.fcl.R;
import java.util.List;

public class ProfileAdapter extends RecyclerView.Adapter<ProfileAdapter.ViewHolder> {

    public interface OnProfileSelectListener {
        void onSelect(LauncherProfile profile);
    }

    private final List<LauncherProfile> profiles;
    private final OnProfileSelectListener listener;
    private int selectedPosition = 0;

    public ProfileAdapter(List<LauncherProfile> profiles, OnProfileSelectListener listener) {
        this.profiles = profiles;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_custom_profile, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LauncherProfile item = profiles.get(position);
        holder.title.setText(item.title);
        holder.version.setText(item.mcVersion);

        if (position == selectedPosition) {
            holder.container.setBackgroundResource(R.drawable.bg_card_selected);
        } else {
            holder.container.setBackgroundResource(R.drawable.bg_card_normal);
        }

        holder.itemView.setOnClickListener(v -> {
            int previous = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(previous);
            notifyItemChanged(selectedPosition);
            listener.onSelect(item);
        });
    }

    @Override
    public int getItemCount() {
        return profiles.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout container;
        TextView title, version;

        ViewHolder(View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.card_container);
            title = itemView.findViewById(R.id.profile_title);
            version = itemView.findViewById(R.id.profile_version);
        }
    }
}
