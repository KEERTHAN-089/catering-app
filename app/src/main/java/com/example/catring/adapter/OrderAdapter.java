package com.example.catring.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catring.R;
import com.example.catring.model.Order;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
    
    private List<Order> orderList;
    private OnOrderClickListener listener;
    
    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }
    
    public OrderAdapter(List<Order> orderList, OnOrderClickListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orderList.get(position);

        String rawOrderId = order.getId();
        if (rawOrderId == null || rawOrderId.isEmpty()) {
            rawOrderId = "UNKNOWN";
        }
        String displayOrderId = rawOrderId.length() > 8 ? rawOrderId.substring(0, 8) : rawOrderId;
        holder.tvOrderId.setText("Order #" + displayOrderId);

        String customerName = order.getCustomerName();
        holder.tvCustomerName.setText(customerName != null && !customerName.isEmpty()
                ? "Customer: " + customerName
                : "Customer ID: " + order.getCustomerId());

        holder.tvTotalAmount.setText(String.format(Locale.getDefault(), "₹%.2f", order.getTotalAmount()));

        String status = order.getStatus() != null ? order.getStatus() : "unknown";
        holder.tvStatus.setText(status.toUpperCase(Locale.getDefault()));

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        long orderDateMillis = order.getOrderDateAsLong();
        holder.tvOrderDate.setText(orderDateMillis > 0
                ? sdf.format(new Date(orderDateMillis))
                : "-");

        // Set status color
        int statusColor;
        switch (status.toLowerCase(Locale.getDefault())) {
            case "pending":
                statusColor = Color.parseColor("#FFA500");
                break;
            case "confirmed":
            case "accepted":
                statusColor = Color.parseColor("#4CAF50");
                break;
            case "cancelled":
            case "rejected":
                statusColor = Color.parseColor("#F44336");
                break;
            case "completed":
                statusColor = Color.parseColor("#2196F3");
                break;
            default:
                statusColor = Color.parseColor("#9E9E9E");
                break;
        }
        holder.tvStatus.setTextColor(statusColor);
        
        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderClick(order);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return orderList != null ? orderList.size() : 0;
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId;
        TextView tvCustomerName;
        TextView tvTotalAmount;
        TextView tvStatus;
        TextView tvOrderDate;
        
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
        }
    }
    
    public void updateOrders(List<Order> newOrders) {
        this.orderList = newOrders;
        notifyDataSetChanged();
    }
}