package com.example.uporabnika_navigacija_in_delo_z_meniji;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.List;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private CarouselAdapter carouselAdapter;
    private CategoryPagerAdapter pagerAdapter;
    private FloatingActionButton fabAdd;

    private String currentSearchQuery = "";
    private boolean isFavoritesOnlyFilter = false;
    private String currentSortOrder = "name_asc";
    private int currentViewMode = TechItemAdapter.VIEW_TYPE_LIST;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply Dark Mode from preferences before super.onCreate
        if (AppRepository.isDarkMode(this)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.drawer_header_title, R.string.drawer_header_subtitle);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Horizontal Carousel
        RecyclerView rvCarousel = findViewById(R.id.rv_carousel);
        rvCarousel.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        carouselAdapter = new CarouselAdapter(this, item -> {
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra("item_id", item.getId());
            startActivity(intent);
        });
        rvCarousel.setAdapter(carouselAdapter);

        // ViewPager2 & TabLayout
        viewPager = findViewById(R.id.view_pager);
        tabLayout = findViewById(R.id.tab_layout);

        pagerAdapter = new CategoryPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(pagerAdapter.getCategoryTitle(position));
        }).attach();

        // FAB Add
        fabAdd = findViewById(R.id.fab_add);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ItemFormActivity.class);
            startActivity(intent);
        });

        // Load saved preferences
        currentViewMode = AppRepository.getViewMode(this).equalsIgnoreCase("grid") ? TechItemAdapter.VIEW_TYPE_GRID : TechItemAdapter.VIEW_TYPE_LIST;
        currentSortOrder = AppRepository.getSortOrder(this);

        refreshAllData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh preferences and data
        currentViewMode = AppRepository.getViewMode(this).equalsIgnoreCase("grid") ? TechItemAdapter.VIEW_TYPE_GRID : TechItemAdapter.VIEW_TYPE_LIST;
        currentSortOrder = AppRepository.getSortOrder(this);
        refreshAllData();
        invalidateOptionsMenu();
    }

    public void refreshAllData() {
        // Refresh Carousel
        List<TechItem> featured = AppRepository.getInstance(this).getFeaturedItems();
        carouselAdapter.setItems(featured);

        // Refresh ViewPager Fragments
        for (int i = 0; i < pagerAdapter.getItemCount(); i++) {
            CategoryFragment fragment = pagerAdapter.getFragment(i);
            if (fragment != null) {
                fragment.setViewMode(currentViewMode);
                fragment.setSortOrder(currentSortOrder);
                fragment.setFilterOnlyFavorites(isFavoritesOnlyFilter);
                fragment.setSearchQuery(currentSearchQuery);
                fragment.refreshData();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);

        // SearchView
        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setQueryHint(getString(R.string.action_search));
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        currentSearchQuery = query;
                        refreshAllData();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        currentSearchQuery = newText;
                        refreshAllData();
                        return true;
                    }
                });
            }
        }

        // Toggle View Icon
        MenuItem toggleItem = menu.findItem(R.id.action_toggle_view);
        if (toggleItem != null) {
            if (currentViewMode == TechItemAdapter.VIEW_TYPE_GRID) {
                toggleItem.setIcon(R.drawable.ic_view_list);
            } else {
                toggleItem.setIcon(R.drawable.ic_view_grid);
            }
        }

        // Favorites filter checkbox
        MenuItem favFilterItem = menu.findItem(R.id.action_filter_favorites);
        if (favFilterItem != null) {
            favFilterItem.setChecked(isFavoritesOnlyFilter);
        }

        // Sort items radio check
        MenuItem sortAsc = menu.findItem(R.id.sort_name_asc);
        MenuItem sortDesc = menu.findItem(R.id.sort_name_desc);
        MenuItem sortPriceAsc = menu.findItem(R.id.sort_price_asc);
        MenuItem sortPriceDesc = menu.findItem(R.id.sort_price_desc);

        if (sortAsc != null && "name_asc".equals(currentSortOrder)) sortAsc.setChecked(true);
        if (sortDesc != null && "name_desc".equals(currentSortOrder)) sortDesc.setChecked(true);
        if (sortPriceAsc != null && "price_asc".equals(currentSortOrder)) sortPriceAsc.setChecked(true);
        if (sortPriceDesc != null && "price_desc".equals(currentSortOrder)) sortPriceDesc.setChecked(true);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add) {
            Intent intent = new Intent(this, ItemFormActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_toggle_view) {
            if (currentViewMode == TechItemAdapter.VIEW_TYPE_LIST) {
                currentViewMode = TechItemAdapter.VIEW_TYPE_GRID;
                AppRepository.setViewMode(this, "grid");
            } else {
                currentViewMode = TechItemAdapter.VIEW_TYPE_LIST;
                AppRepository.setViewMode(this, "list");
            }
            invalidateOptionsMenu();
            refreshAllData();
            return true;
        } else if (id == R.id.sort_name_asc) {
            item.setChecked(true);
            currentSortOrder = "name_asc";
            AppRepository.setSortOrder(this, currentSortOrder);
            refreshAllData();
            return true;
        } else if (id == R.id.sort_name_desc) {
            item.setChecked(true);
            currentSortOrder = "name_desc";
            AppRepository.setSortOrder(this, currentSortOrder);
            refreshAllData();
            return true;
        } else if (id == R.id.sort_price_asc) {
            item.setChecked(true);
            currentSortOrder = "price_asc";
            AppRepository.setSortOrder(this, currentSortOrder);
            refreshAllData();
            return true;
        } else if (id == R.id.sort_price_desc) {
            item.setChecked(true);
            currentSortOrder = "price_desc";
            AppRepository.setSortOrder(this, currentSortOrder);
            refreshAllData();
            return true;
        } else if (id == R.id.action_filter_favorites) {
            isFavoritesOnlyFilter = !isFavoritesOnlyFilter;
            item.setChecked(isFavoritesOnlyFilter);
            refreshAllData();
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            isFavoritesOnlyFilter = false;
            currentSearchQuery = "";
            viewPager.setCurrentItem(0, true);
            refreshAllData();
        } else if (id == R.id.nav_cat_phones) {
            viewPager.setCurrentItem(0, true);
        } else if (id == R.id.nav_cat_laptops) {
            viewPager.setCurrentItem(1, true);
        } else if (id == R.id.nav_cat_watches) {
            viewPager.setCurrentItem(2, true);
        } else if (id == R.id.nav_favorites) {
            isFavoritesOnlyFilter = !isFavoritesOnlyFilter;
            refreshAllData();
            String msg = isFavoritesOnlyFilter ? getString(R.string.action_filter_favorites) : getString(R.string.action_filter_all);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_share_app) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
            shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.app_name) + " - " + getString(R.string.app_subtitle) + "\n\n" + getString(R.string.about_description));
            startActivity(Intent.createChooser(shareIntent, getString(R.string.menu_share_app)));
        } else if (id == R.id.nav_about) {
            startActivity(new Intent(this, AboutActivity.class));
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}