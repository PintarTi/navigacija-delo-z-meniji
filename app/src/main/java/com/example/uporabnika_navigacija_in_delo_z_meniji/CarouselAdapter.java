package com.example.uporabnika_navigacija_in_delo_z_meniji;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(TechItem item);
    }

    private final Context context;
    private final List<TechItem> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public CarouselAdapter(Context context, OnItemClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setItems(List<TechItem> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_carousel, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TechItem item = items.get(position);
        holder.txtTitle.setText(item.getTitle());
        holder.txtDesc.setText(item.getShortDescription());
        holder.txtPrice.setText(String.format(Locale.getDefault(), "%.2f €", item.getPrice()));

        int resId = context.getResources().getIdentifier(item.getImageName(), "drawable", context.getPackageName());
        if (resId != 0) {
            holder.imgItem.setImageResource(resId);
        } else {
            holder.imgItem.setImageResource(R.drawable.img_phone);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgItem;
        TextView txtTitle, txtDesc, txtPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgItem = itemView.findViewById(R.id.img_carousel_item);
            txtTitle = itemView.findViewById(R.id.txt_carousel_title);
            txtDesc = itemView.findViewById(R.id.txt_carousel_desc);
            txtPrice = itemView.findViewById(R.id.txt_carousel_price);
        }
    }
}