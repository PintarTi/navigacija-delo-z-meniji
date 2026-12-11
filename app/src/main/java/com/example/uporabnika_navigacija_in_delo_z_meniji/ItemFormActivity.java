package com.example.uporabnika_navigacija_in_delo_z_meniji;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;
import java.util.UUID;

public class ItemFormActivity extends AppCompatActivity {

    private String editingItemId = null;
    private TechItem editingItem = null;

    private TextInputLayout tilTitle, tilShortDesc, tilLongDesc, tilPrice;
    private TextInputEditText etTitle, etShortDesc, etLongDesc, etPrice;
    private Spinner spinnerCategory;
    private MaterialSwitch switchFeatured;

    private static final String[] CATEGORIES = new String[]{
            AppRepository.CAT_PHONES,
            AppRepository.CAT_LAPTOPS,
            AppRepository.CAT_WATCHES
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_form);

        Toolbar toolbar = findViewById(R.id.toolbar_form);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        tilTitle = findViewById(R.id.til_title);
        tilShortDesc = findViewById(R.id.til_short_desc);
        tilLongDesc = findViewById(R.id.til_long_desc);
        tilPrice = findViewById(R.id.til_price);

        etTitle = findViewById(R.id.et_form_title);
        etShortDesc = findViewById(R.id.et_form_short_desc);
        etLongDesc = findViewById(R.id.et_form_long_desc);
        etPrice = findViewById(R.id.et_form_price);

        spinnerCategory = findViewById(R.id.spinner_category);
        switchFeatured = findViewById(R.id.switch_featured);

        MaterialButton btnSave = findViewById(R.id.btn_save_item);
        MaterialButton btnCancel = findViewById(R.id.btn_cancel_form);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        if (getIntent().hasExtra("item_id")) {
            editingItemId = getIntent().getStringExtra("item_id");
            editingItem = AppRepository.getInstance(this).getItemById(editingItemId);
        }

        if (editingItem != null) {
            setTitle(R.string.form_title_edit);
            etTitle.setText(editingItem.getTitle());
            etShortDesc.setText(editingItem.getShortDescription());
            etLongDesc.setText(editingItem.getLongDescription());
            etPrice.setText(String.format(Locale.US, "%.2f", editingItem.getPrice()));
            switchFeatured.setChecked(editingItem.isFeatured());

            for (int i = 0; i < CATEGORIES.length; i++) {
                if (CATEGORIES[i].equalsIgnoreCase(editingItem.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        } else {
            setTitle(R.string.form_title_add);
        }

        btnSave.setOnClickListener(v -> saveItem());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveItem() {
        tilTitle.setError(null);
        tilShortDesc.setError(null);
        tilLongDesc.setError(null);
        tilPrice.setError(null);

        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String shortDesc = etShortDesc.getText() != null ? etShortDesc.getText().toString().trim() : "";
        String longDesc = etLongDesc.getText() != null ? etLongDesc.getText().toString().trim() : "";
        String priceStr = etPrice.getText() != null ? etPrice.getText().toString().trim() : "";
        String selectedCategory = (String) spinnerCategory.getSelectedItem();
        boolean isFeatured = switchFeatured.isChecked();

        boolean valid = true;

        if (title.isEmpty()) {
            tilTitle.setError(getString(R.string.form_err_title_required));
            valid = false;
        }

        if (shortDesc.isEmpty()) {
            tilShortDesc.setError(getString(R.string.form_err_short_desc_required));
            valid = false;
        }

        if (longDesc.isEmpty()) {
            tilLongDesc.setError(getString(R.string.form_err_long_desc_required));
            valid = false;
        }

        double price = 0.0;
        try {
            priceStr = priceStr.replace(',', '.');
            price = Double.parseDouble(priceStr);
            if (price < 0) {
                tilPrice.setError(getString(R.string.form_err_price_invalid));
                valid = false;
            }
        } catch (Exception e) {
            tilPrice.setError(getString(R.string.form_err_price_invalid));
            valid = false;
        }

        if (!valid) {
            return;
        }

        String imageName = "img_phone";
        if (selectedCategory.equalsIgnoreCase(AppRepository.CAT_LAPTOPS)) {
            imageName = "img_laptop";
        } else if (selectedCategory.equalsIgnoreCase(AppRepository.CAT_WATCHES)) {
            imageName = "img_watch";
        }

        if (editingItem != null) {
            editingItem.setTitle(title);
            editingItem.setCategory(selectedCategory);
            editingItem.setShortDescription(shortDesc);
            editingItem.setLongDescription(longDesc);
            editingItem.setPrice(price);
            editingItem.setFeatured(isFeatured);
            editingItem.setImageName(imageName);
            AppRepository.getInstance(this).updateItem(editingItem);
        } else {
            TechItem newItem = new TechItem(
                    UUID.randomUUID().toString(),
                    title,
                    selectedCategory,
                    shortDesc,
                    longDesc,
                    price,
                    false,
                    isFeatured,
                    imageName
            );
            AppRepository.getInstance(this).addItem(newItem);
        }

        Toast.makeText(this, R.string.toast_item_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}