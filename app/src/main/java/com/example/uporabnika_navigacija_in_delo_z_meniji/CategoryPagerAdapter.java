package com.example.uporabnika_navigacija_in_delo_z_meniji;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.HashMap;
import java.util.Map;

public class CategoryPagerAdapter extends FragmentStateAdapter {

    private static final String[] CATEGORIES = new String[]{
            AppRepository.CAT_PHONES,
            AppRepository.CAT_LAPTOPS,
            AppRepository.CAT_WATCHES
    };

    private final Map<Integer, CategoryFragment> fragmentMap = new HashMap<>();

    public CategoryPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        CategoryFragment fragment = CategoryFragment.newInstance(CATEGORIES[position]);
        fragmentMap.put(position, fragment);
        return fragment;
    }

    @Override
    public int getItemCount() {
        return CATEGORIES.length;
    }

    public CategoryFragment getFragment(int position) {
        return fragmentMap.get(position);
    }

    public String getCategoryTitle(int position) {
        if (position >= 0 && position < CATEGORIES.length) {
            return CATEGORIES[position];
        }
        return "";
    }
}