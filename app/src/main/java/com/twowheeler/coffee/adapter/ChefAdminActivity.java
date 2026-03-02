package com.all.adapter;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.all.DatabaseHelper;
import com.all.Item;
import com.all.Order;
import com.all.R;

import java.util.ArrayList;
import java.util.List;

public class ChefAdminActivity extends AppCompatActivity {

    private ListView lvOrders;
    private Button btnClearAll;
    private DatabaseHelper db;
    private List<Order> orders = new ArrayList<>();
    private OrdersAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chef_admin);

        db = new DatabaseHelper(this);
        lvOrders = findViewById(R.id.lvOrders);
        btnClearAll = findViewById(R.id.btnClearAll);

        adapter = new OrdersAdapter();
        lvOrders.setAdapter(adapter);

        btnClearAll.setOnClickListener(v -> {
            for (Order order : orders) {
                db.deleteOrder(order.id);
            }
            loadOrders();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        orders.clear();
        orders.addAll(db.getAllOrders());
        adapter.notifyDataSetChanged();
    }

    class OrdersAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return orders.size();
        }

        @Override
        public Object getItem(int position) {
            return orders.get(position);
        }

        @Override
        public long getItemId(int position) {
            return orders.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(ChefAdminActivity.this)
                        .inflate(R.layout.order_list_item, parent, false);
            }

            TextView header = convertView.findViewById(R.id.tvOrderHeader);
            TextView body = convertView.findViewById(R.id.tvOrderBody);
            Button btnComplete = convertView.findViewById(R.id.btnComplete);

            Order o = orders.get(position);
            header.setText("Table " + o.table + "  •  " + o.time + "  •  " + o.paymentStatus);

            StringBuilder sb = new StringBuilder();
            double total = 0;
            for (Item i : o.items) {
                sb.append(i.name).append(" x ").append(i.qty)
                        .append(" — ₹").append(String.format("%.2f", i.price * i.qty)).append("\n");
                total += i.price * i.qty;
            }
            sb.append("\nTotal: ₹").append(String.format("%.2f", total));
            body.setText(sb.toString());

            btnComplete.setOnClickListener(v -> {
                db.deleteOrder(o.id);
                loadOrders();
                Toast.makeText(ChefAdminActivity.this, "Order completed", Toast.LENGTH_SHORT).show();
            });

            return convertView;
        }
    }
}
