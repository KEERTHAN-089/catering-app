package com.example.catring.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catring.R;
import com.example.catring.model.Order;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CatererOrderAdapter extends RecyclerView.Adapter<CatererOrderAdapter.ViewHolder> {

    private Context context;
    private List<Order> orders;
    private OrderActionListener listener;
    private NumberFormat currencyFormatter;
    private SimpleDateFormat dateFormat;

    public interface OrderActionListener {
        void onAcceptOrder(Order order);
        void onRejectOrder(Order order);
    }

    public CatererOrderAdapter(Context context, List<Order> orders, OrderActionListener listener) {
        this.context = context;
        this.orders = orders;
        this.listener = listener;
        this.currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_caterer_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        
        // Set order details
        holder.tvOrderId.setText("Order #" + order.getId().substring(0, Math.min(8, order.getId().length())));
        
        // Display customer name instead of ID
        String customerName = order.getCustomerName();
        if (customerName != null && !customerName.isEmpty()) {
            holder.tvCustomerName.setText("Customer: " + customerName);
        } else {
            holder.tvCustomerName.setText("Customer ID: " + order.getCustomerId());
        }
        
        holder.tvPrice.setText(currencyFormatter.format(order.getTotalPrice()));
        holder.tvPeople.setText("People: " + order.getNumPeople());
        
        // Format and set date
        long orderDateMillis = order.getOrderDateAsLong();
        if (orderDateMillis != 0) {
            holder.tvDate.setText("Event Date: " + dateFormat.format(new Date(orderDateMillis)));
        } else {
            holder.tvDate.setText("Event Date: Not specified");
        }
        
        // Set status and buttons visibility based on current status
        String status = order.getStatus();
        holder.tvStatus.setText("Status: " + status);
        
        // Set status color
        int statusColor;
        switch (order.getStatus().toLowerCase()) {
            case "pending":
                statusColor = Color.parseColor("#FFA500"); // Orange
                holder.btnAccept.setVisibility(View.VISIBLE);
                holder.btnReject.setVisibility(View.VISIBLE);
                break;
            case "confirmed":
            case "accepted":
                statusColor = Color.parseColor("#4CAF50"); // Green
                holder.btnAccept.setVisibility(View.GONE);
                holder.btnReject.setVisibility(View.GONE);
                break;
            case "cancelled":
            case "rejected":
                statusColor = Color.parseColor("#F44336"); // Red
                holder.btnAccept.setVisibility(View.GONE);
                holder.btnReject.setVisibility(View.GONE);
                break;
            case "completed":
                statusColor = Color.parseColor("#2196F3"); // Blue
                holder.btnAccept.setVisibility(View.GONE);
                holder.btnReject.setVisibility(View.GONE);
                break;
            default:
                statusColor = Color.parseColor("#9E9E9E"); // Gray
                holder.btnAccept.setVisibility(View.GONE);
                holder.btnReject.setVisibility(View.GONE);
                break;
        }
        holder.tvStatus.setTextColor(statusColor);
        
        // Set button click listeners
        holder.btnAccept.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAcceptOrder(order);
            }
        });
        
        holder.btnReject.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRejectOrder(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId;
        TextView tvCustomerName;
        TextView tvPrice;
        TextView tvPeople;
        TextView tvDate;
        TextView tvStatus;
        Button btnAccept;
        Button btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvPeople = itemView.findViewById(R.id.tvPeople);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
