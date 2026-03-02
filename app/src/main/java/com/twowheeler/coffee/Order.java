package com.all;

import java.util.List;

public class Order {
    public long id;
    public String table;
    public String time;
    public List<Item> items;
    public String paymentStatus;

    public Order() {}

    public Order(String table, String time, List<Item> items, String paymentStatus) {
        this.table = table;
        this.time = time;
        this.items = items;
        this.paymentStatus = paymentStatus;
    }

    public Order(long id, String table, String time, List<Item> items, String paymentStatus) {
        this.id = id;
        this.table = table;
        this.time = time;
        this.items = items;
        this.paymentStatus = paymentStatus;
    }
}
