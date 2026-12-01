package com.eman.campuslostfound;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(ItemModel item);
        void onItemLongClick(ItemModel item, View view);
        void onMoreOptionsClick(ItemModel item, View view);
    }

    private final Context context;
    private List<ItemModel> itemList;
    private final OnItemClickListener listener;

    public ItemAdapter(Context context, List<ItemModel> itemList, OnItemClickListener listener) {
        this.context = context;
        this.itemList = itemList;
        this.listener = listener;
    }

    public void updateList(List<ItemModel> newList) {
        this.itemList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_lost_found, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ItemModel item = itemList.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvLocation.setText(item.getLocation());
        holder.tvDate.setText(item.getDate());

        // Type badge ("LOST" vs "FOUND")
        if ("LOST".equalsIgnoreCase(item.getType())) {
            holder.tvType.setText("LOST");
            holder.tvType.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.error)));
        } else {
            holder.tvType.setText("FOUND");
            holder.tvType.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.success)));
        }

        // Status
        if ("Claimed".equalsIgnoreCase(item.getStatus())) {
            holder.tvStatus.setText("• Claimed");
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        } else {
            holder.tvStatus.setText("• Open");
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.success));
        }

        // Category icon styling
        setupCategoryIcon(holder, item.getCategory());

        // Item Click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(item);
        });

        // Context Menu Long Click
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onItemLongClick(item, v);
                return true;
            }
            return false;
        });

        // Popup Menu Click
        holder.ibMoreOptions.setOnClickListener(v -> {
            if (listener != null) listener.onMoreOptionsClick(item, v);
        });
    }

    private void setupCategoryIcon(ViewHolder holder, String category) {
        if (category == null) category = "Other";

        switch (category) {
            case "Electronics":
                holder.flIconBg.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.icon_bg_1)));
                holder.ivIcon.setImageResource(R.drawable.ic_search);
                holder.ivIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.icon_tint_1)));
                break;
            case "Cards & IDs":
                holder.flIconBg.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.icon_bg_2)));
                holder.ivIcon.setImageResource(R.drawable.ic_claim);
                holder.ivIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.icon_tint_2)));
                break;
            case "Keys & Badges":
                holder.flIconBg.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.icon_bg_3)));
                holder.ivIcon.setImageResource(R.drawable.ic_lock);
                holder.ivIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.icon_tint_3)));
                break;
            case "Bags & Backpacks":
                holder.flIconBg.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.icon_bg_4)));
                holder.ivIcon.setImageResource(R.drawable.ic_list);
                holder.ivIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.icon_tint_4)));
                break;
            default:
                holder.flIconBg.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.icon_bg_5)));
                holder.ivIcon.setImageResource(R.drawable.ic_tag);
                holder.ivIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.icon_tint_5)));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return itemList != null ? itemList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        FrameLayout flIconBg;
        ImageView ivIcon;
        TextView tvTitle, tvType, tvLocation, tvDate, tvStatus;
        ImageButton ibMoreOptions;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            flIconBg = itemView.findViewById(R.id.fl_icon_bg);
            ivIcon = itemView.findViewById(R.id.iv_category_icon);
            tvTitle = itemView.findViewById(R.id.tv_item_title);
            tvType = itemView.findViewById(R.id.tv_item_type);
            tvLocation = itemView.findViewById(R.id.tv_item_location);
            tvDate = itemView.findViewById(R.id.tv_item_date);
            tvStatus = itemView.findViewById(R.id.tv_item_status);
            ibMoreOptions = itemView.findViewById(R.id.ib_more_options);
        }
    }
}