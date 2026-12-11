package com.example.uporabnika_navigacija_in_delo_z_meniji;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class TechItem implements Serializable {
    private String id;
    private String title;
    private String category;
    private String shortDescription;
    private String longDescription;
    private double price;
    private boolean isFavorite;
    private boolean isFeatured;
    private String imageName;

    public TechItem() {
        this.id = UUID.randomUUID().toString();
    }

    public TechItem(String id, String title, String category, String shortDescription, String longDescription, double price, boolean isFavorite, boolean isFeatured, String imageName) {
        this.id = (id != null && !id.isEmpty()) ? id : UUID.randomUUID().toString();
        this.title = title;
        this.category = category;
        this.shortDescription = shortDescription;
        this.longDescription = longDescription;
        this.price = price;
        this.isFavorite = isFavorite;
        this.isFeatured = isFeatured;
        this.imageName = imageName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getLongDescription() {
        return longDescription;
    }

    public void setLongDescription(String longDescription) {
        this.longDescription = longDescription;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public boolean isFeatured() {
        return isFeatured;
    }

    public void setFeatured(boolean featured) {
        isFeatured = featured;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TechItem techItem = (TechItem) o;
        return Objects.equals(id, techItem.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}