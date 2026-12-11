package com.example.uporabnika_navigacija_in_delo_z_meniji;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class CategoryFragment extends Fragment {

    private static final String ARG_CATEGORY_NAME = "arg_category_name";

    private String categoryName;
    private RecyclerView recyclerView;
    private TextView txtEmptyState;
    private TechItemAdapter adapter;

    private String searchQuery = "";
    private boolean filterOnlyFavorites = false;
    private String sortOrder = "name_asc";
    private int currentViewMode = TechItemAdapter.VIEW_TYPE_LIST;

    public static CategoryFragment newInstance(String categoryName) {
        CategoryFragment fragment = new CategoryFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY_NAME, categoryName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            categoryName = getArguments().getString(ARG_CATEGORY_NAME, "");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.rv_category_items);
        txtEmptyState = view.findViewById(R.id.txt_empty_state);

        Context context = requireContext();
        currentViewMode = AppRepository.getViewMode(context).equalsIgnoreCase("grid") ? TechItemAdapter.VIEW_TYPE_GRID : TechItemAdapter.VIEW_TYPE_LIST;
        sortOrder = AppRepository.getSortOrder(context);

        adapter = new TechItemAdapter(context, item -> {
            // Open Detail
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("item_id", item.getId());
            startActivity(intent);
        }, item -> {
            // Favorite click
            boolean isFav = AppRepository.getInstance(context).toggleFavorite(item.getId());
            String msg = isFav ? getString(R.string.toast_fav_added) : getString(R.string.toast_fav_removed);
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).refreshAllData();
            } else {
                refreshData();
            }
        });

        adapter.setViewType(currentViewMode);
        updateLayoutManager();
        recyclerView.setAdapter(adapter);

        refreshData();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    public void updateLayoutManager() {
        if (recyclerView == null || getContext() == null) return;
        if (currentViewMode == TechItemAdapter.VIEW_TYPE_GRID) {
            recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        } else {
            recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        }
        if (adapter != null) {
            adapter.setViewType(currentViewMode);
        }
    }

    public void setViewMode(int viewMode) {
        this.currentViewMode = viewMode;
        updateLayoutManager();
    }

    public int getViewMode() {
        return currentViewMode;
    }

    public void setSearchQuery(String query) {
        this.searchQuery = query;
        refreshData();
    }

    public void setFilterOnlyFavorites(boolean onlyFavorites) {
        this.filterOnlyFavorites = onlyFavorites;
        refreshData();
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
        refreshData();
    }

    public void refreshData() {
        if (getContext() == null || adapter == null) return;

        AppRepository repo = AppRepository.getInstance(requireContext());
        List<TechItem> source = repo.getAllItems();

        List<TechItem> filtered = repo.filterAndSortItems(source, searchQuery, categoryName, filterOnlyFavorites, sortOrder);
        adapter.setItems(filtered);

        if (filtered.isEmpty()) {
            txtEmptyState.setVisibility(View.VISIBLE);
            if (filterOnlyFavorites) {
                txtEmptyState.setText(R.string.empty_favorites);
            } else {
                txtEmptyState.setText(R.string.empty_category);
            }
        } else {
            txtEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        TechItem selected = adapter.getSelectedItemForContext();
        if (selected == null) {
            return super.onContextItemSelected(item);
        }

        int itemId = item.getItemId();
        Context context = requireContext();

        if (itemId == R.id.ctx_edit) {
            Intent intent = new Intent(context, ItemFormActivity.class);
            intent.putExtra("item_id", selected.getId());
            startActivity(intent);
            return true;
        } else if (itemId == R.id.ctx_share) {
            shareItem(selected);
            return true;
        } else if (itemId == R.id.ctx_delete) {
            showDeleteDialog(selected);
            return true;
        } else if (itemId == R.id.ctx_favorite) {
            boolean isFav = AppRepository.getInstance(context).toggleFavorite(selected.getId());
            String msg = isFav ? getString(R.string.toast_fav_added) : getString(R.string.toast_fav_removed);
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).refreshAllData();
            } else {
                refreshData();
            }
            return true;
        } else if (itemId == R.id.ctx_copy) {
            copyItemToClipboard(selected);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void shareItem(TechItem item) {
        String shareText = String.format(Locale.getDefault(),
                "%s (%s)\nCena: %.2f €\n\n%s\n\n%s",
                item.getTitle(), item.getCategory(), item.getPrice(),
                item.getShortDescription(), item.getLongDescription());

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_item_subject, item.getTitle()));
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.context_share)));
    }

    private void showDeleteDialog(TechItem item) {
        Context context = requireContext();
        new AlertDialog.Builder(context)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, item.getTitle()))
                .setPositiveButton(R.string.dialog_delete_confirm, (dialog, which) -> {
                    AppRepository.getInstance(context).deleteItem(item.getId());
                    Toast.makeText(context, R.string.toast_item_deleted, Toast.LENGTH_SHORT).show();
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).refreshAllData();
                    } else {
                        refreshData();
                    }
                })
                .setNegativeButton(R.string.dialog_delete_cancel, null)
                .show();
    }

    private void copyItemToClipboard(TechItem item) {
        Context context = requireContext();
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            String clipText = item.getTitle() + " - " + item.getShortDescription() + " (" + String.format(Locale.getDefault(), "%.2f €", item.getPrice()) + ")";
            ClipData clip = ClipData.newPlainText(item.getTitle(), clipText);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(context, R.string.toast_item_copied, Toast.LENGTH_SHORT).show();
        }
    }
}