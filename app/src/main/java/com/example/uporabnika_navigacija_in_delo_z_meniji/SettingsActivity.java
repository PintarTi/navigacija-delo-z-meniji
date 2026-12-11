package com.example.uporabnika_navigacija_in_delo_z_meniji;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.materialswitch.MaterialSwitch;

public class SettingsActivity extends AppCompatActivity {

    private MaterialSwitch switchDarkMode;
    private RadioGroup rgViewMode;
    private RadioButton rbList, rbGrid;
    private Spinner spinnerSort;

    private static final String[] SORT_OPTIONS_DISPLAY = new String[]{
            "Naslov (A -> Z)",
            "Naslov (Z -> A)",
            "Cena (Najnižja prvo)",
            "Cena (Najvišja prvo)"
    };

    private static final String[] SORT_OPTIONS_KEYS = new String[]{
            "name_asc",
            "name_desc",
            "price_asc",
            "price_desc"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar_settings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        switchDarkMode = findViewById(R.id.switch_dark_mode);
        rgViewMode = findViewById(R.id.rg_view_mode);
        rbList = findViewById(R.id.rb_view_list);
        rbGrid = findViewById(R.id.rb_view_grid);
        spinnerSort = findViewById(R.id.spinner_settings_sort);

        // Load saved preferences
        boolean darkMode = AppRepository.isDarkMode(this);
        switchDarkMode.setChecked(darkMode);

        String viewMode = AppRepository.getViewMode(this);
        if ("grid".equalsIgnoreCase(viewMode)) {
            rbGrid.setChecked(true);
        } else {
            rbList.setChecked(true);
        }

        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, SORT_OPTIONS_DISPLAY);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        String currentSortKey = AppRepository.getSortOrder(this);
        for (int i = 0; i < SORT_OPTIONS_KEYS.length; i++) {
            if (SORT_OPTIONS_KEYS[i].equalsIgnoreCase(currentSortKey)) {
                spinnerSort.setSelection(i);
                break;
            }
        }

        // Listeners
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            AppRepository.setDarkMode(this, isChecked);
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        rgViewMode.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_view_grid) {
                AppRepository.setViewMode(this, "grid");
            } else {
                AppRepository.setViewMode(this, "list");
            }
        });

        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < SORT_OPTIONS_KEYS.length) {
                    AppRepository.setSortOrder(SettingsActivity.this, SORT_OPTIONS_KEYS[position]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}