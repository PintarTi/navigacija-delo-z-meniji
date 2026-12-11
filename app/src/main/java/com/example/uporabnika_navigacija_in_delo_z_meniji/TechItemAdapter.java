package com.example.uporabnika_navigacija_in_delo_z_meniji;

import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TechItemAdapter extends RecyclerView.Adapter<TechItemAdapter.ItemViewHolder> {

    public static final int VIEW_TYPE_LIST = 0;
    public static final int VIEW_TYPE_GRID = 1;

    public interface OnItemClickListener {
        void onItemClick(TechItem item);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(TechItem item);
    }

    private final Context context;
    private final List<TechItem> items = new ArrayList<>();
    private final OnItemClickListener clickListener;
    private final OnFavoriteClickListener favoriteClickListener;
    private int currentViewType = VIEW_TYPE_LIST;
    private TechItem selectedItemForContext;

    public TechItemAdapter(Context context, OnItemClickListener clickListener, OnFavoriteClickListener favoriteClickListener) {
        this.context = context;
        this.clickListener = clickListener;
        this.favoriteClickListener = favoriteClickListener;
    }

    public void setViewType(int viewType) {
        if (this.currentViewType != viewType) {
            this.currentViewType = viewType;
            notifyDataSetChanged();
        }
    }

    public int getViewType() {
        return currentViewType;
    }

    public void setItems(List<TechItem> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    public TechItem getSelectedItemForContext() {
        return selectedItemForContext;
    }

    @Override
    public int getItemViewType(int position) {
        return currentViewType;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = (viewType == VIEW_TYPE_GRID) ? R.layout.item_grid : R.layout.item_card;
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new ItemViewHolder(view, viewType);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        TechItem item = items.get(position);
        holder.txtTitle.setText(item.getTitle());
        holder.txtCategory.setText(item.getCategory());
        holder.txtShortDesc.setText(item.getShortDescription());
        holder.txtPrice.setText(String.format(Locale.getDefault(), "%.2f €", item.getPrice()));

        int resId = context.getResources().getIdentifier(item.getImageName(), "drawable", context.getPackageName());
        if (resId != 0) {
            holder.imgItem.setImageResource(resId);
        } else {
            holder.imgItem.setImageResource(R.drawable.img_phone);
        }

        if (item.isFavorite()) {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite);
        } else {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite_border);
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClick(item);
            }
        });

        holder.btnFavorite.setOnClickListener(v -> {
            if (favoriteClickListener != null) {
                favoriteClickListener.onFavoriteClick(item);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            selectedItemForContext = item;
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class ItemViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        ImageView imgItem;
        TextView txtTitle, txtCategory, txtShortDesc, txtPrice;
        ImageButton btnFavorite;

        public ItemViewHolder(@NonNull View itemView, int viewType) {
            super(itemView);
            if (viewType == VIEW_TYPE_GRID) {
                imgItem = itemView.findViewById(R.id.img_grid_item);
                txtTitle = itemView.findViewById(R.id.txt_grid_title);
                txtCategory = itemView.findViewById(R.id.txt_grid_category);
                txtShortDesc = itemView.findViewById(R.id.txt_grid_short_desc);
                txtPrice = itemView.findViewById(R.id.txt_grid_price);
                btnFavorite = itemView.findViewById(R.id.btn_grid_favorite);
            } else {
                imgItem = itemView.findViewById(R.id.img_item);
                txtTitle = itemView.findViewById(R.id.txt_item_title);
                txtCategory = itemView.findViewById(R.id.txt_item_category);
                txtShortDesc = itemView.findViewById(R.id.txt_item_short_desc);
                txtPrice = itemView.findViewById(R.id.txt_item_price);
                btnFavorite = itemView.findViewById(R.id.btn_item_favorite);
            }

            itemView.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            int position = getBindingAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                selectedItemForContext = items.get(position);
                menu.setHeaderTitle(selectedItemForContext.getTitle());
                menu.add(ContextMenu.NONE, R.id.ctx_edit, ContextMenu.NONE, R.string.context_edit);
                menu.add(ContextMenu.NONE, R.id.ctx_share, ContextMenu.NONE, R.string.context_share);
                menu.add(ContextMenu.NONE, R.id.ctx_delete, ContextMenu.NONE, R.string.context_delete);

                int favStringRes = selectedItemForContext.isFavorite() ? R.string.context_unfavorite : R.string.context_favorite;
                menu.add(ContextMenu.NONE, R.id.ctx_favorite, ContextMenu.NONE, favStringRes);

                menu.add(ContextMenu.NONE, R.id.ctx_copy, ContextMenu.NONE, R.string.context_copy);
            }
        }
    }
}