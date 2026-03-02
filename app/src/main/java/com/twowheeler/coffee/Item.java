package com.all;

public class Item {
    public long id;
    public String name;
    public double price;
    public int qty;
    public int image;
    public long categoryId;

    public Item() {}

    public Item(String name, double price, int qty) {
        this.name = name;
        this.price = price;
        this.qty = qty;
    }

    public Item(String name, double price, int qty, int image) {
        this.name = name;
        this.price = price;
        this.qty = qty;
        this.image = image;
    }

    public Item(String name, double price, int qty, int image, long categoryId) {
        this.name = name;
        this.price = price;
        this.qty = qty;
        this.image = image;
        this.categoryId = categoryId;
    }
}
