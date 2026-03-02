package com.all.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.all.Item;
import com.all.Order;
import com.all.R;

import java.util.List;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderHistoryViewHolder> {

    private List<Order> orderList;

    public OrderHistoryAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_history_item, parent, false);
        return new OrderHistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderHistoryViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.tvOrderIdTime.setText(String.format("Order #%d - %s", order.id, order.time));

        StringBuilder itemsStr = new StringBuilder("Items: ");
        double total = 0;
        for (Item item : order.items) {
            itemsStr.append(String.format("%s x%d, ", item.name, item.qty));
            total += item.price * item.qty;
        }
        if (itemsStr.length() > 7) { // "Items: " is 7 chars long
            holder.tvOrderItems.setText(itemsStr.toString().substring(0, itemsStr.length() - 2)); // Remove trailing comma and space
        } else {
            holder.tvOrderItems.setText("No items");
        }

        holder.tvOrderTotal.setText(String.format("Total: ₹%.2f", total));
        holder.tvPaymentStatus.setText("Status: " + order.paymentStatus);
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderHistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderIdTime, tvOrderItems, tvOrderTotal, tvPaymentStatus;

        public OrderHistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderIdTime = itemView.findViewById(R.id.tv_order_id_time);
            tvOrderItems = itemView.findViewById(R.id.tv_order_items);
            tvOrderTotal = itemView.findViewById(R.id.tv_order_total);
            tvPaymentStatus = itemView.findViewById(R.id.tv_payment_status);
        }
    }
}
