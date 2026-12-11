package com.example.uporabnika_navigacija_in_delo_z_meniji;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class AppRepository {
    private static final String FILE_NAME = "tech_items.json";
    private static final String PREFS_NAME = "tech_hub_prefs";
    public static final String KEY_DARK_MODE = "key_dark_mode";
    public static final String KEY_VIEW_MODE = "key_view_mode"; // "list" or "grid"
    public static final String KEY_SORT_ORDER = "key_sort_order"; // "name_asc", "name_desc", "price_asc", "price_desc"

    public static final String CAT_PHONES = "Pametni telefoni";
    public static final String CAT_LAPTOPS = "Prenosni računalniki";
    public static final String CAT_WATCHES = "Pametne ure & Dodatki";

    private static AppRepository instance;
    private final Context context;
    private final List<TechItem> items = new ArrayList<>();

    private AppRepository(Context context) {
        this.context = context.getApplicationContext();
        loadItems();
    }

    public static synchronized AppRepository getInstance(Context context) {
        if (instance == null) {
            instance = new AppRepository(context);
        }
        return instance;
    }

    private void loadItems() {
        items.clear();
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            seedInitialData();
            saveItems();
            return;
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] data = new byte[(int) file.length()];
            int bytesRead = 0;
            while (bytesRead < data.length) {
                int read = fis.read(data, bytesRead, data.length - bytesRead);
                if (read == -1) break;
                bytesRead += read;
            }
            String jsonStr = new String(data, 0, bytesRead, StandardCharsets.UTF_8);
            JSONArray jsonArray = new JSONArray(jsonStr);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                TechItem item = new TechItem(
                        obj.optString("id", UUID.randomUUID().toString()),
                        obj.optString("title", ""),
                        obj.optString("category", CAT_PHONES),
                        obj.optString("shortDescription", ""),
                        obj.optString("longDescription", ""),
                        obj.optDouble("price", 0.0),
                        obj.optBoolean("isFavorite", false),
                        obj.optBoolean("isFeatured", false),
                        obj.optString("imageName", "img_phone")
                );
                items.add(item);
            }
        } catch (Exception e) {
            e.printStackTrace();
            seedInitialData();
            saveItems();
        }
    }

    private void saveItems() {
        try {
            JSONArray jsonArray = new JSONArray();
            for (TechItem item : items) {
                JSONObject obj = new JSONObject();
                obj.put("id", item.getId());
                obj.put("title", item.getTitle());
                obj.put("category", item.getCategory());
                obj.put("shortDescription", item.getShortDescription());
                obj.put("longDescription", item.getLongDescription());
                obj.put("price", item.getPrice());
                obj.put("isFavorite", item.isFavorite());
                obj.put("isFeatured", item.isFeatured());
                obj.put("imageName", item.getImageName());
                jsonArray.put(obj);
            }

            File file = new File(context.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(jsonArray.toString(2).getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void seedInitialData() {
        items.clear();

        // 1. Pametni telefoni (5 items)
        items.add(new TechItem(UUID.randomUUID().toString(), "Samsung Galaxy S24 Ultra", CAT_PHONES,
                "Zmogljiv pametni telefon z pisalom S-Pen",
                "Vodilni telefon z 6.8-palčnim Dynamic AMOLED 2X zaslonom 120Hz, procesorjem Snapdragon 8 Gen 3, 200 MP primarno kamero ter naprednimi funkcijami Galaxy AI in titanovim ohišjem.",
                1449.99, true, true, "img_phone"));

        items.add(new TechItem(UUID.randomUUID().toString(), "Apple iPhone 15 Pro Max", CAT_PHONES,
                "Vrhunski pametni telefon iz titana z A17 Pro",
                "Apple vodilni model z ohišjem iz titana, prilagodljivim gumbom Action Button, sistemom trojnih kamer z 5x optično povečavo ter priključkom USB-C.",
                1499.00, false, true, "img_phone"));

        items.add(new TechItem(UUID.randomUUID().toString(), "Google Pixel 8 Pro", CAT_PHONES,
                "Pametni telefon z napredno umetno inteligenco",
                "Google pametni telefon z procesorjem Tensor G3, naprednim urejevalnikom fotografij Magic Editor, termometrom in 7-letno podporo za posodobitve Android.",
                999.00, true, false, "img_phone"));

        items.add(new TechItem(UUID.randomUUID().toString(), "Xiaomi 14 Ultra", CAT_PHONES,
                "Fotografski telefon z Leica optiko",
                "Telefon z štirimi 50 MP kamerami z optiko Leica, 1-palčnim glavnim senzorjem, 120W hitrim polnjenjem ter 5000 mAh baterijo.",
                1299.99, false, false, "img_phone"));

        items.add(new TechItem(UUID.randomUUID().toString(), "OnePlus 12", CAT_PHONES,
                "Hitro polnjenje in izjemna zmogljivost",
                "Zmogljiv telefon z 5400 mAh baterijo, 100W SuperVOOC žičnim polnjenjem, 50W brezžičnim polnjenjem in 2K 120Hz zaslonom.",
                899.00, false, false, "img_phone"));

        // 2. Prenosni računalniki (5 items)
        items.add(new TechItem(UUID.randomUUID().toString(), "Apple MacBook Pro 16 M3 Max", CAT_LAPTOPS,
                "Profesionalni prenosnik za najzahtevnejša opravila",
                "Poganja ga nabor čipov M3 Max z 36 GB združenega pomnilnika, 1 TB SSD, Liquid Retina XDR zaslonom ter baterijo z delovanjem do 22 ur.",
                3999.00, true, true, "img_laptop"));

        items.add(new TechItem(UUID.randomUUID().toString(), "Dell XPS 16 OLED", CAT_LAPTOPS,
                "Eleganten prenosnik z 4K OLED zaslonom",
                "Aluminijasto ohišje z procesorjem Intel Core Ultra 9, grafično kartico NVIDIA RTX 4070, 32 GB RAM in prelepim 4K Touch OLED zaslonom.",
                2799.00, false, true, "img_laptop"));

        items.add(new TechItem(UUID.randomUUID().toString(), "Lenovo ThinkPad X1 Carbon Gen 12", CAT_LAPTOPS,
                "Poslovni prenosnik z vrhunsko tipkovnico",
                "Izjemno lahka konstrukcija iz ogljikovih vlaken, certifikat Intel Evo, robustna vojaška izdelava ter vrhunska varnostne funkcije.",
                2199.00, false, false, "img_laptop"));

        items.add(new TechItem(UUID.randomUUID().toString(), "ASUS ROG Zephyrus G16", CAT_LAPTOPS,
                "Zmogljiv igričarski in ustvarjalni prenosnik",
                "Tanek igričarski prenosnik z ROG Nebula OLED 240Hz zaslonom, procesorjem Intel Ultra 7 in grafikami RTX 4080.",
                2499.99, true, false, "img_laptop"));

        items.add(new TechItem(UUID.randomUUID().toString(), "HP Spectre x360 14", CAT_LAPTOPS,
                "Vsestranski 2-v-1 konvertibilni prenosnik",
                "Zaslon na dotik, priloženo pisalo, Intel Core Ultra 7, 360-stopinjski tečaj ter odličen avdio sistem Bang & Olufsen.",
                1699.00, false, false, "img_laptop"));

        // 3. Pametne ure & Dodatki (5 items)
        items.add(new TechItem(UUID.randomUUID().toString(), "Apple Watch Ultra 2", CAT_WATCHES,
                "Robustna pametna ura za športnike in raziskovalce",
                "Titanovo ohišje 49 mm, do 36 ur baterije, natančen dvofrekvenčni GPS, globonomer ter izjemno svetel zaslon 3000 nitov.",
                899.00, true, true, "img_watch"));

        items.add(new TechItem(UUID.randomUUID().toString(), "Samsung Galaxy Watch6 Classic", CAT_WATCHES,
                "Pametna ura z vrtečo luneto",
                "Napredno spremljanje zdravja, analiza sestave telesa, merjenje EKG, analize spanja ter klasičen dizajn z vrtečo koronico.",
                419.00, false, false, "img_watch"));

        items.add(new TechItem(UUID.randomUUID().toString(), "Garmin Fenix 7 Pro Sapphire Solar", CAT_WATCHES,
                "Športna ura z neprekosljivo baterijo",
                "Vgrajena LED svetilka, solarno polnjenje Sapphire Solar, podrobni topografski zemljevidi in napredne športne analitike.",
                799.99, false, false, "img_watch"));

        items.add(new TechItem(UUID.randomUUID().toString(), "Sony WH-1000XM5", CAT_WATCHES,
                "Slušalke z najboljšim aktivnim dušenjem hrupa",
                "Brezžične naglavne slušalke z dvo-procesorskim sistemom ANC, 30 urami delovanja ter izjemno čistim zvokom visoke ločljivosti.",
                379.00, true, false, "img_headphones"));

        items.add(new TechItem(UUID.randomUUID().toString(), "Apple iPad Pro 12.9 M2", CAT_WATCHES,
                "Zmogljiva tablica z Liquid Retina XDR zaslonom",
                "Poganja jo nabor čipov M2, podpora za Apple Pencil 2 z lebdenjem, mini-LED tehnologija osvetlitve ter zmogljivost računalnika.",
                1349.00, false, false, "img_tablet"));
    }

    public synchronized List<TechItem> getAllItems() {
        return new ArrayList<>(items);
    }

    public synchronized List<TechItem> getItemsByCategory(String category) {
        List<TechItem> result = new ArrayList<>();
        for (TechItem item : items) {
            if (item.getCategory().equalsIgnoreCase(category)) {
                result.add(item);
            }
        }
        return result;
    }

    public synchronized List<TechItem> getFeaturedItems() {
        List<TechItem> result = new ArrayList<>();
        for (TechItem item : items) {
            if (item.isFeatured()) {
                result.add(item);
            }
        }
        return result;
    }

    public synchronized List<TechItem> getFavoriteItems() {
        List<TechItem> result = new ArrayList<>();
        for (TechItem item : items) {
            if (item.isFavorite()) {
                result.add(item);
            }
        }
        return result;
    }

    public synchronized TechItem getItemById(String id) {
        for (TechItem item : items) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    public synchronized void addItem(TechItem item) {
        if (item.getId() == null || item.getId().isEmpty()) {
            item.setId(UUID.randomUUID().toString());
        }
        items.add(0, item);
        saveItems();
    }

    public synchronized void updateItem(TechItem updatedItem) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(updatedItem.getId())) {
                items.set(i, updatedItem);
                saveItems();
                return;
            }
        }
    }

    public synchronized void deleteItem(String id) {
        items.removeIf(item -> item.getId().equals(id));
        saveItems();
    }

    public synchronized boolean toggleFavorite(String id) {
        TechItem item = getItemById(id);
        if (item != null) {
            item.setFavorite(!item.isFavorite());
            saveItems();
            return item.isFavorite();
        }
        return false;
    }

    public synchronized List<TechItem> filterAndSortItems(List<TechItem> source, String query, String categoryFilter, boolean onlyFavorites, String sortOrder) {
        List<TechItem> filtered = new ArrayList<>();
        String q = (query != null) ? query.trim().toLowerCase() : "";

        for (TechItem item : source) {
            boolean matchesCategory = (categoryFilter == null || categoryFilter.isEmpty() || item.getCategory().equalsIgnoreCase(categoryFilter));
            boolean matchesFav = (!onlyFavorites || item.isFavorite());
            boolean matchesQuery = q.isEmpty()
                    || item.getTitle().toLowerCase().contains(q)
                    || item.getShortDescription().toLowerCase().contains(q)
                    || item.getLongDescription().toLowerCase().contains(q);

            if (matchesCategory && matchesFav && matchesQuery) {
                filtered.add(item);
            }
        }

        if (sortOrder != null) {
            switch (sortOrder) {
                case "name_desc":
                    filtered.sort((a, b) -> b.getTitle().compareToIgnoreCase(a.getTitle()));
                    break;
                case "price_asc":
                    filtered.sort(Comparator.comparingDouble(TechItem::getPrice));
                    break;
                case "price_desc":
                    filtered.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
                    break;
                case "name_asc":
                default:
                    filtered.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
                    break;
            }
        }

        return filtered;
    }

    // SharedPreferences Helpers
    public static boolean isDarkMode(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_DARK_MODE, false);
    }

    public static void setDarkMode(Context context, boolean darkMode) {
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_DARK_MODE, darkMode).apply();
    }

    public static String getViewMode(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_VIEW_MODE, "list");
    }

    public static void setViewMode(Context context, String viewMode) {
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_VIEW_MODE, viewMode).apply();
    }

    public static String getSortOrder(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_SORT_ORDER, "name_asc");
    }

    public static void setSortOrder(Context context, String sortOrder) {
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_SORT_ORDER, sortOrder).apply();
    }
}