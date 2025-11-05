package com.example.catring.adapter;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catring.R;
import com.example.catring.model.CartItem;
import com.example.catring.model.Order;
import com.example.catring.model.OrderItem;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.OrderViewHolder> {
    
    private Context context;
    private List<Order> ordersList;
    private Map<String, String> catererNames;
    private SimpleDateFormat dateFormat;
    private NumberFormat currencyFormatter;
    
    public OrdersAdapter(Context context, List<Order> ordersList) {
        this.context = context;
        this.ordersList = ordersList;
        this.catererNames = new HashMap<>();
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        this.currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);
    }
    
    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = ordersList.get(position);

        String rawOrderId = order.getId();
        if (rawOrderId == null || rawOrderId.isEmpty()) {
            rawOrderId = "UNKNOWN";
        }
        String displayOrderId = rawOrderId.length() > 8 ? rawOrderId.substring(0, 8) : rawOrderId;
        holder.tvOrderId.setText("Order #" + displayOrderId);
        
        // Set caterer name
        String catererId = order.getCatererId();
        String catererName = order.getCatererName();
        if (catererName != null && !catererName.trim().isEmpty()) {
            holder.tvCatererName.setText("Caterer: " + catererName);
        } else if (catererNames.containsKey(catererId)) {
            holder.tvCatererName.setText("Caterer: " + catererNames.get(catererId));
        } else {
            holder.tvCatererName.setText("Caterer: " + catererId);
            fetchCatererName(catererId, holder.tvCatererName);
        }

        // Set customer name
        String customerName = order.getCustomerName();
        if (customerName != null && !customerName.isEmpty()) {
            holder.tvCustomerName.setText("Customer: " + customerName);
            holder.tvCustomerName.setVisibility(View.VISIBLE);
        } else {
            holder.tvCustomerName.setVisibility(View.GONE);
        }
        
        // Format status text and color
        String status = order.getStatus();
        holder.tvStatus.setText(formatStatus(status));
        holder.tvStatus.setTextColor(getStatusColor(status));

        long orderDateMillis = order.getOrderDateAsLong();
        holder.tvOrderDate.setText(orderDateMillis > 0
                ? dateFormat.format(new Date(orderDateMillis))
                : "-");

        Date eventDate = order.getEventDateAsDate();
        holder.tvEventDate.setText(eventDate != null
                ? dateFormat.format(eventDate)
                : context.getString(R.string.label_event_date_na));
        
        // Set number of people and total price
        holder.tvNumPeople.setText(String.valueOf(order.getNumPeople()));
        holder.tvTotalAmount.setText(currencyFormatter.format(order.getTotalPrice()));
        
        // Set view details button click listener
        holder.btnViewDetails.setOnClickListener(v -> {
            showOrderDetailsDialog(order);
        });
    }
    
    @Override
    public int getItemCount() {
        return ordersList.size();
    }
    
    public void updateData(List<Order> newOrdersList) {
        this.ordersList = newOrdersList;
        notifyDataSetChanged();
    }
    
    // Format status string for better display
    private String formatStatus(String status) {
        if (status == null || status.isEmpty()) {
            return "Unknown";
        }
        
        // Capitalize first letter
        return status.substring(0, 1).toUpperCase() + status.substring(1);
    }
    
    // Get color based on order status
    private int getStatusColor(String status) {
        if (status == null) {
            return ContextCompat.getColor(context, R.color.secondary_text);
        }
        switch (status.toLowerCase(Locale.getDefault())) {
            case "pending":
                return ContextCompat.getColor(context, R.color.accent);
            case "accepted":
                return ContextCompat.getColor(context, R.color.green);
            case "rejected":
                return ContextCompat.getColor(context, R.color.red);
            case "completed":
                return ContextCompat.getColor(context, R.color.primary);
            default:
                return ContextCompat.getColor(context, R.color.secondary_text);
        }
    }
    
    // Fetch caterer name from Firestore
    private void fetchCatererName(String catererId, final TextView textView) {
        FirebaseFirestore.getInstance()
            .collection("caterers")
            .document(catererId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String name = documentSnapshot.getString("name");
                    if (name != null && !name.isEmpty()) {
                        catererNames.put(catererId, name);
                        textView.setText(name);
                    } else {
                        textView.setText("Unknown Caterer");
                    }
                } else {
                    textView.setText("Unknown Caterer");
                }
            })
            .addOnFailureListener(e -> {
                textView.setText("Unknown Caterer");
            });
    }
    
    // Show order details dialog
    private void showOrderDetailsDialog(Order order) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_order_details);
        
        TextView tvTotalPrice = dialog.findViewById(R.id.tvTotalPrice);
        Button btnClose = dialog.findViewById(R.id.btnClose);
        TextView tvEmptyState = dialog.findViewById(R.id.tvEmptyState);
        RecyclerView rvOrderItems = dialog.findViewById(R.id.rvOrderItems);
        rvOrderItems.setLayoutManager(new LinearLayoutManager(context));

        List<?> rawItems = order.getItems();
        List<OrderItem> orderItems = mapToOrderItems(rawItems);
        if (!orderItems.isEmpty()) {
            rvOrderItems.setAdapter(new OrderItemAdapter(orderItems));
            tvEmptyState.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.VISIBLE);
        }
        
        // Set total price
        tvTotalPrice.setText(currencyFormatter.format(order.getTotalPrice()));
        
        // Set close button click listener
        btnClose.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }
    
    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvCatererName, tvStatus, tvOrderDate, tvEventDate, tvNumPeople, tvTotalAmount, tvOrderId, tvCustomerName;
        Button btnViewDetails;
        
        OrderViewHolder(View itemView) {
            super(itemView);
            tvCatererName = itemView.findViewById(R.id.tvCatererName);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvEventDate = itemView.findViewById(R.id.tvEventDate);
            tvNumPeople = itemView.findViewById(R.id.tvNumPeople);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }

    @SuppressWarnings("unchecked")
    private List<OrderItem> mapToOrderItems(List<?> rawItems) {
        List<OrderItem> mapped = new ArrayList<>();
        if (rawItems == null) {
            return mapped;
        }
        for (Object raw : rawItems) {
            if (raw instanceof CartItem) {
                CartItem cartItem = (CartItem) raw;
                mapped.add(new OrderItem(
                        cartItem.getMenuItemId(),
                        cartItem.getName(),
                        cartItem.getPrice(),
                        cartItem.getQuantity()
                ));
            } else if (raw instanceof Map) {
                Map<String, Object> itemMap = (Map<String, Object>) raw;
                String menuItemId = (String) itemMap.get("menuItemId");
                String name = (String) itemMap.get("name");
                Number priceNumber = (Number) itemMap.get("price");
                Number quantityNumber = (Number) itemMap.get("quantity");
                double price = priceNumber != null ? priceNumber.doubleValue() : 0d;
                int quantity = quantityNumber != null ? quantityNumber.intValue() : 0;
                mapped.add(new OrderItem(menuItemId, name, price, quantity));
            }
        }
        return mapped;
    }
}
