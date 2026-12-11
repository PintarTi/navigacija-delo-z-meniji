package com.example.uporabnika_navigacija_in_delo_z_meniji;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private String itemId;
    private TechItem currentItem;

    private ImageView imgImage;
    private TextView txtTitle, txtCategory, txtPrice, txtShortDesc, txtLongDesc;
    private MaterialButton btnFavorite, btnShare, btnEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        itemId = getIntent().getStringExtra("item_id");

        imgImage = findViewById(R.id.img_detail_image);
        txtTitle = findViewById(R.id.txt_detail_title);
        txtCategory = findViewById(R.id.txt_detail_category);
        txtPrice = findViewById(R.id.txt_detail_price);
        txtShortDesc = findViewById(R.id.txt_detail_short_desc);
        txtLongDesc = findViewById(R.id.txt_detail_long_desc);
        btnFavorite = findViewById(R.id.btn_detail_favorite);
        btnShare = findViewById(R.id.btn_detail_share);
        btnEdit = findViewById(R.id.btn_detail_edit);

        registerForContextMenu(findViewById(R.id.txt_detail_title));

        btnFavorite.setOnClickListener(v -> {
            if (currentItem != null) {
                boolean isFav = AppRepository.getInstance(this).toggleFavorite(currentItem.getId());
                updateFavoriteButton(isFav);
                String msg = isFav ? getString(R.string.toast_fav_added) : getString(R.string.toast_fav_removed);
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        });

        btnShare.setOnClickListener(v -> {
            if (currentItem != null) {
                shareItem(currentItem);
            }
        });

        btnEdit.setOnClickListener(v -> {
            if (currentItem != null) {
                Intent intent = new Intent(this, ItemFormActivity.class);
                intent.putExtra("item_id", currentItem.getId());
                startActivity(intent);
            }
        });

        loadItemDetails();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItemDetails();
    }

    private void loadItemDetails() {
        if (itemId == null) {
            finish();
            return;
        }

        currentItem = AppRepository.getInstance(this).getItemById(itemId);
        if (currentItem == null) {
            finish();
            return;
        }

        setTitle(currentItem.getTitle());
        txtTitle.setText(currentItem.getTitle());
        txtCategory.setText(currentItem.getCategory());
        txtPrice.setText(String.format(Locale.getDefault(), "%.2f €", currentItem.getPrice()));
        txtShortDesc.setText(currentItem.getShortDescription());
        txtLongDesc.setText(currentItem.getLongDescription());

        int resId = getResources().getIdentifier(currentItem.getImageName(), "drawable", getPackageName());
        if (resId != 0) {
            imgImage.setImageResource(resId);
        } else {
            imgImage.setImageResource(R.drawable.img_phone);
        }

        updateFavoriteButton(currentItem.isFavorite());
    }

    private void updateFavoriteButton(boolean isFavorite) {
        if (isFavorite) {
            btnFavorite.setIconResource(R.drawable.ic_favorite);
        } else {
            btnFavorite.setIconResource(R.drawable.ic_favorite_border);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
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

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (currentItem != null) {
            menu.setHeaderTitle(currentItem.getTitle());
            menu.add(ContextMenu.NONE, R.id.ctx_edit, ContextMenu.NONE, R.string.context_edit);
            menu.add(ContextMenu.NONE, R.id.ctx_share, ContextMenu.NONE, R.string.context_share);
            menu.add(ContextMenu.NONE, R.id.ctx_delete, ContextMenu.NONE, R.string.context_delete);
            int favRes = currentItem.isFavorite() ? R.string.context_unfavorite : R.string.context_favorite;
            menu.add(ContextMenu.NONE, R.id.ctx_favorite, ContextMenu.NONE, favRes);
            menu.add(ContextMenu.NONE, R.id.ctx_copy, ContextMenu.NONE, R.string.context_copy);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (currentItem == null) return super.onContextItemSelected(item);

        int id = item.getItemId();
        if (id == R.id.ctx_edit) {
            Intent intent = new Intent(this, ItemFormActivity.class);
            intent.putExtra("item_id", currentItem.getId());
            startActivity(intent);
            return true;
        } else if (id == R.id.ctx_share) {
            shareItem(currentItem);
            return true;
        } else if (id == R.id.ctx_delete) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(getString(R.string.dialog_delete_message, currentItem.getTitle()))
                    .setPositiveButton(R.string.dialog_delete_confirm, (dialog, which) -> {
                        AppRepository.getInstance(this).deleteItem(currentItem.getId());
                        Toast.makeText(this, R.string.toast_item_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton(R.string.dialog_delete_cancel, null)
                    .show();
            return true;
        } else if (id == R.id.ctx_favorite) {
            boolean isFav = AppRepository.getInstance(this).toggleFavorite(currentItem.getId());
            updateFavoriteButton(isFav);
            String msg = isFav ? getString(R.string.toast_fav_added) : getString(R.string.toast_fav_removed);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.ctx_copy) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                String clipText = currentItem.getTitle() + " - " + currentItem.getShortDescription() + " (" + String.format(Locale.getDefault(), "%.2f €", currentItem.getPrice()) + ")";
                ClipData clip = ClipData.newPlainText(currentItem.getTitle(), clipText);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, R.string.toast_item_copied, Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        return super.onContextItemSelected(item);
    }
}