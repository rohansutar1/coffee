package com.all.adapter;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.all.DatabaseHelper;
import com.all.Item;
import com.all.Order;
import com.all.OrderHistoryActivity;
import com.all.PaymentActivity;
import com.all.R;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CustomerOrderActivity extends AppCompatActivity {
    private EditText etTable;
    private TextView tvTotal;
    private Button btnPayWithCash, btnPayOnline, btnOrderHistory;
    private DatabaseHelper db;
    private List<Item> menuItems;
    private List<View> itemViews = new ArrayList<>();
    private ActivityResultLauncher<Intent> paymentLauncher;
    private double currentTotal = 0;
    private long categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_order);

        categoryId = getIntent().getLongExtra("category_id", 0);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = new DatabaseHelper(this);
        menuItems = db.getItemsByCategory(categoryId);

        etTable = findViewById(R.id.etTable);
        tvTotal = findViewById(R.id.tvTotal);
        btnPayWithCash = findViewById(R.id.btnPayWithCash);
        btnPayOnline = findViewById(R.id.btnPayOnline);
        btnOrderHistory = findViewById(R.id.btnOrderHistory);

        paymentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        placeOrder("Paid Online");
                    }
                });

        LinearLayout menuLayout = findViewById(R.id.menu_items_container);
        for (Item item : menuItems) {
            View itemView = getLayoutInflater().inflate(R.layout.menu_item, menuLayout, false);
            ImageView ivItem = itemView.findViewById(R.id.iv_item);
            CheckBox cb = itemView.findViewById(R.id.cb_item);
            EditText qty = itemView.findViewById(R.id.qty_item);

            ivItem.setImageResource(item.image);
            cb.setText(String.format("%s (₹%.2f)", item.name, item.price));
            cb.setTag(item);
            qty.setTag(item);

            cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                qty.setEnabled(isChecked);
                if (!isChecked) qty.setText("1");
                updateTotal();
            });

            qty.setOnKeyListener((v, keyCode, event) -> {
                updateTotal();
                return false;
            });

            itemViews.add(itemView);
            menuLayout.addView(itemView);
        }

        btnPayWithCash.setOnClickListener(v -> placeOrder("Paid by Cash"));
        btnPayOnline.setOnClickListener(v -> {
            if (validateOrder()) {
                Intent intent = new Intent(this, PaymentActivity.class);
                intent.putExtra("total_amount", currentTotal);
                paymentLauncher.launch(intent);
            }
        });
        btnOrderHistory.setOnClickListener(v -> startActivity(new Intent(this, OrderHistoryActivity.class)));

        updateTotal();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void updateTotal() {
        currentTotal = 0;
        for (View itemView : itemViews) {
            CheckBox cb = itemView.findViewById(R.id.cb_item);
            if (cb.isChecked()) {
                EditText qty = itemView.findViewById(R.id.qty_item);
                Item item = (Item) cb.getTag();
                currentTotal += item.price * parseQty(qty);
            }
        }
        tvTotal.setText(String.format("Total: ₹%.2f", currentTotal));
    }

    private int parseQty(EditText et) {
        try {
            return Integer.parseInt(et.getText().toString());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private boolean validateOrder() {
        String table = etTable.getText().toString().trim();
        if (table.isEmpty()) {
            Toast.makeText(this, "Please enter your table number.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (getOrderedItems().isEmpty()) {
            Toast.makeText(this, "Please select at least one item.", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private List<Item> getOrderedItems() {
        List<Item> orderedItems = new ArrayList<>();
        for (View itemView : itemViews) {
            CheckBox cb = itemView.findViewById(R.id.cb_item);
            if (cb.isChecked()) {
                EditText qty = itemView.findViewById(R.id.qty_item);
                Item item = (Item) cb.getTag();
                item.qty = parseQty(qty);
                orderedItems.add(item);
            }
        }
        return orderedItems;
    }

    private void placeOrder(String paymentStatus) {
        if (!validateOrder()) {
            return;
        }

        String table = etTable.getText().toString().trim();
        List<Item> orderedItems = getOrderedItems();
        String time = DateFormat.getDateTimeInstance().format(new Date());
        Order order = new Order(table, time, orderedItems, paymentStatus);
        db.addOrder(order);

        Toast.makeText(this, "Order placed! The chef has received your order.", Toast.LENGTH_SHORT).show();
        finish();
    }
}
