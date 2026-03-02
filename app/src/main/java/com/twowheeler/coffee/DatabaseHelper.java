package com.all;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "coffeeshop.db";
    private static final int DATABASE_VERSION = 9;

    private static final String TABLE_CATEGORIES = "categories";
    private static final String TABLE_ITEMS = "items";
    private static final String TABLE_ORDERS = "orders";
    private static final String TABLE_ORDER_ITEMS = "order_items";

    private static final String KEY_ID = "id";
    private static final String KEY_CATEGORY_NAME = "name";

    private static final String KEY_ITEM_NAME = "name";
    private static final String KEY_ITEM_PRICE = "price";
    private static final String KEY_ITEM_IMAGE = "image";
    private static final String KEY_ITEM_CATEGORY_ID = "category_id";

    private static final String KEY_ORDER_TABLE = "table_number";
    private static final String KEY_ORDER_TIME = "time";
    private static final String KEY_ORDER_PAYMENT_STATUS = "payment_status";

    private static final String KEY_ORDER_ID = "order_id";
    private static final String KEY_ITEM_ID = "item_id";
    private static final String KEY_QUANTITY = "quantity";

    private static final String CREATE_TABLE_CATEGORIES = "CREATE TABLE " + TABLE_CATEGORIES + "("
            + KEY_ID + " INTEGER PRIMARY KEY,"
            + KEY_CATEGORY_NAME + " TEXT" + ")";

    private static final String CREATE_TABLE_ITEMS = "CREATE TABLE " + TABLE_ITEMS + "("
            + KEY_ID + " INTEGER PRIMARY KEY,"
            + KEY_ITEM_NAME + " TEXT,"
            + KEY_ITEM_PRICE + " REAL,"
            + KEY_ITEM_IMAGE + " INTEGER,"
            + KEY_ITEM_CATEGORY_ID + " INTEGER" + ")";

    private static final String CREATE_TABLE_ORDERS = "CREATE TABLE " + TABLE_ORDERS + "("
            + KEY_ID + " INTEGER PRIMARY KEY,"
            + KEY_ORDER_TABLE + " TEXT,"
            + KEY_ORDER_TIME + " TEXT,"
            + KEY_ORDER_PAYMENT_STATUS + " TEXT" + ")";

    private static final String CREATE_TABLE_ORDER_ITEMS = "CREATE TABLE " + TABLE_ORDER_ITEMS + "("
            + KEY_ID + " INTEGER PRIMARY KEY,"
            + KEY_ORDER_ID + " INTEGER,"
            + KEY_ITEM_ID + " INTEGER,"
            + KEY_QUANTITY + " INTEGER" + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_CATEGORIES);
        db.execSQL(CREATE_TABLE_ITEMS);
        db.execSQL(CREATE_TABLE_ORDERS);
        db.execSQL(CREATE_TABLE_ORDER_ITEMS);
        addInitialCategories(db);
        addInitialItems(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        onCreate(db);
    }

    private void addInitialCategories(SQLiteDatabase db) {
        addCategory(db, new Category("Hot Coffee"));
        addCategory(db, new Category("Cold Coffee"));
        addCategory(db, new Category("Snacks"));
    }

    private void addCategory(SQLiteDatabase db, Category category) {
        ContentValues values = new ContentValues();
        values.put(KEY_CATEGORY_NAME, category.name);
        db.insert(TABLE_CATEGORIES, null, values);
    }

    private void addInitialItems(SQLiteDatabase db) {
        addItem(db, new Item("Espresso", 150, 0, R.drawable.espresso, 1));
        addItem(db, new Item("Americano", 160, 0, R.drawable.amorino, 1));
        addItem(db, new Item("Cappuccino", 120, 0, R.drawable.cappuccino, 1));
        addItem(db, new Item("Latte", 140, 0, R.drawable.latte, 1));
        addItem(db, new Item("Flat White", 180, 0, R.drawable.flat_white, 1));
        addItem(db, new Item("Mocha", 100, 0, R.drawable.mocha, 1));
        addItem(db, new Item("Coffee One", 170, 0, R.drawable.coffee1, 1));

        addItem(db, new Item("Iced Latte", 180, 0, R.drawable.latte, 2));
        addItem(db, new Item("Cold Brew", 200, 0, R.drawable.coffee1, 2));
        addItem(db, new Item("Frappuccino", 220, 0, R.drawable.last, 2));
        addItem(db, new Item("Iced Mocha", 190, 0, R.drawable.mocha, 2));

        addItem(db, new Item("Croissant", 120, 0, R.drawable.last, 3));
        addItem(db, new Item("Muffin", 90, 0, R.drawable.coffee1, 3));
        addItem(db, new Item("Cookie", 50, 0, R.drawable.latte, 3));
        addItem(db, new Item("Sandwich", 150, 0, R.drawable.espresso, 3));
    }

    private void addItem(SQLiteDatabase db, Item item) {
        ContentValues values = new ContentValues();
        values.put(KEY_ITEM_NAME, item.name);
        values.put(KEY_ITEM_PRICE, item.price);
        values.put(KEY_ITEM_IMAGE, item.image);
        values.put(KEY_ITEM_CATEGORY_ID, item.categoryId);
        db.insert(TABLE_ITEMS, null, values);
    }

    public List<Category> getAllCategories() {
        List<Category> categoryList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_CATEGORIES;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(selectQuery, null);
        if (c.moveToFirst()) {
            do {
                Category category = new Category();
                category.id = c.getLong(c.getColumnIndexOrThrow(KEY_ID));
                category.name = c.getString(c.getColumnIndexOrThrow(KEY_CATEGORY_NAME));
                categoryList.add(category);
            } while (c.moveToNext());
        }
        c.close();
        return categoryList;
    }

    public List<Item> getItemsByCategory(long categoryId) {
        List<Item> itemList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ITEMS + " WHERE " + KEY_ITEM_CATEGORY_ID + " = " + categoryId;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(selectQuery, null);
        if (c.moveToFirst()) {
            do {
                Item item = new Item();
                item.id = c.getLong(c.getColumnIndexOrThrow(KEY_ID));
                item.name = c.getString(c.getColumnIndexOrThrow(KEY_ITEM_NAME));
                item.price = c.getDouble(c.getColumnIndexOrThrow(KEY_ITEM_PRICE));
                item.image = c.getInt(c.getColumnIndexOrThrow(KEY_ITEM_IMAGE));
                item.categoryId = c.getLong(c.getColumnIndexOrThrow(KEY_ITEM_CATEGORY_ID));
                itemList.add(item);
            } while (c.moveToNext());
        }
        c.close();
        return itemList;
    }

    public long addOrder(Order order) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues orderValues = new ContentValues();
        orderValues.put(KEY_ORDER_TABLE, order.table);
        orderValues.put(KEY_ORDER_TIME, order.time);
        orderValues.put(KEY_ORDER_PAYMENT_STATUS, order.paymentStatus);
        long orderId = db.insert(TABLE_ORDERS, null, orderValues);
        for (Item item : order.items) {
            ContentValues orderItemValues = new ContentValues();
            orderItemValues.put(KEY_ORDER_ID, orderId);
            orderItemValues.put(KEY_ITEM_ID, item.id);
            orderItemValues.put(KEY_QUANTITY, item.qty);
            db.insert(TABLE_ORDER_ITEMS, null, orderItemValues);
        }
        return orderId;
    }

    public List<Order> getAllOrders() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Order> orderList = new ArrayList<>();
        String selectOrdersQuery = "SELECT * FROM " + TABLE_ORDERS;
        Cursor orderCursor = db.rawQuery(selectOrdersQuery, null);
        if (orderCursor.moveToFirst()) {
            do {
                long orderId = orderCursor.getLong(orderCursor.getColumnIndexOrThrow(KEY_ID));
                String table = orderCursor.getString(orderCursor.getColumnIndexOrThrow(KEY_ORDER_TABLE));
                String time = orderCursor.getString(orderCursor.getColumnIndexOrThrow(KEY_ORDER_TIME));
                String paymentStatus = orderCursor.getString(orderCursor.getColumnIndexOrThrow(KEY_ORDER_PAYMENT_STATUS));
                List<Item> items = new ArrayList<>();
                String selectOrderItemsQuery = "SELECT i." + KEY_ID + ", i." + KEY_ITEM_NAME + ", i." + KEY_ITEM_PRICE + ", i." + KEY_ITEM_IMAGE + ", oi." + KEY_QUANTITY +
                        " FROM " + TABLE_ORDER_ITEMS + " oi" +
                        " JOIN " + TABLE_ITEMS + " i ON oi." + KEY_ITEM_ID + " = i." + KEY_ID +
                        " WHERE oi." + KEY_ORDER_ID + " = " + orderId;
                Cursor itemCursor = db.rawQuery(selectOrderItemsQuery, null);
                if (itemCursor.moveToFirst()) {
                    do {
                        Item item = new Item();
                        item.id = itemCursor.getLong(itemCursor.getColumnIndexOrThrow(KEY_ID));
                        item.name = itemCursor.getString(itemCursor.getColumnIndexOrThrow(KEY_ITEM_NAME));
                        item.price = itemCursor.getDouble(itemCursor.getColumnIndexOrThrow(KEY_ITEM_PRICE));
                        item.image = itemCursor.getInt(itemCursor.getColumnIndexOrThrow(KEY_ITEM_IMAGE));
                        item.qty = itemCursor.getInt(itemCursor.getColumnIndexOrThrow(KEY_QUANTITY));
                        items.add(item);
                    } while (itemCursor.moveToNext());
                }
                itemCursor.close();
                orderList.add(new Order(orderId, table, time, items, paymentStatus));
            } while (orderCursor.moveToNext());
        }
        orderCursor.close();
        return orderList;
    }

    public void deleteOrder(long orderId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ORDERS, KEY_ID + " = ?", new String[]{String.valueOf(orderId)});
        db.delete(TABLE_ORDER_ITEMS, KEY_ORDER_ID + " = ?", new String[]{String.valueOf(orderId)});
    }
}
