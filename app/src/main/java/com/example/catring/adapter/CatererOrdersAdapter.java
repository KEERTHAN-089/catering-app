package com.example.catring.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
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

public class CatererOrdersAdapter extends RecyclerView.Adapter<CatererOrdersAdapter.OrderViewHolder> {

    private Context context;
    private List<Order> orderList;
    private OrderActionListener listener;
    private NumberFormat currencyFormatter;
    private SimpleDateFormat dateFormat;

    public interface OrderActionListener {
        void onAcceptOrder(Order order);
        void onRejectOrder(Order order);
    }

    public CatererOrdersAdapter(Context context, List<Order> orderList, OrderActionListener listener) {
        this.context = context;
        this.orderList = orderList;
        this.listener = listener;
        this.currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_caterer_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        // Fix: Use getId() instead of getOrderId()
        holder.tvOrderId.setText("Order #" + order.getId().substring(0, Math.min(8, order.getId().length())));

        // Display customer name instead of ID
        String customerName = order.getCustomerName();
        if (customerName != null && !customerName.isEmpty()) {
            holder.tvCustomerName.setText("Customer: " + customerName);
        } else {
            holder.tvCustomerName.setText("Customer ID: " + order.getCustomerId());
        }

        // Set order details
        holder.tvPrice.setText(currencyFormatter.format(order.getTotalPrice()));
        holder.tvPeople.setText("People: " + order.getNumPeople());
        
        Date eventDate = order.getEventDateAsDate();
        if (eventDate != null) {
            holder.tvDate.setText("Event Date: " + dateFormat.format(eventDate));
        } else {
            holder.tvDate.setText("Event Date: Not specified");
        }

        // Handle status and actions visibility
        String status = order.getStatus();
        holder.tvStatus.setText("Status: " + status);
        
        if ("Pending".equals(status)) {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_blue_dark));
            holder.layoutActions.setVisibility(View.VISIBLE);
        } else if ("Accepted".equals(status)) {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
            holder.layoutActions.setVisibility(View.GONE);
        } else if ("Rejected".equals(status)) {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
            holder.layoutActions.setVisibility(View.GONE);
        }

        // Set click listeners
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
        return orderList.size();
    }

    public void updateOrders(List<Order> newOrders) {
        this.orderList = newOrders;
        notifyDataSetChanged();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId;
        TextView tvCustomerName;
        TextView tvPrice;
        TextView tvPeople;
        TextView tvDate;
        TextView tvStatus;
        Button btnAccept;
        Button btnReject;
        LinearLayout layoutActions;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvPeople = itemView.findViewById(R.id.tvPeople);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
            layoutActions = itemView.findViewById(R.id.layoutActions);
        }
    }
}
