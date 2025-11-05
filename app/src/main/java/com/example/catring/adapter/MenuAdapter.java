package com.example.catring.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catring.R;
import com.example.catring.model.MenuItemData;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {
    
    private List<MenuItemData> menuItems;
    private OnMenuItemClickListener listener;
    private NumberFormat currencyFormatter;
    
    public interface OnMenuItemClickListener {
        void onItemSelected(com.example.catring.model.MenuItemData item, boolean isSelected);
        void onQuantityChanged(com.example.catring.model.MenuItemData item, int quantity);
    }
    
    public MenuAdapter(List<MenuItemData> menuItems, OnMenuItemClickListener listener) {
        this.menuItems = menuItems;
        this.listener = listener;
        this.currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);
    }
    
    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_menu, parent, false);
        return new MenuViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MenuItemData item = menuItems.get(position);
        
        holder.tvItemName.setText(item.getName());
        holder.tvPrice.setText(currencyFormatter.format(item.getPrice()));
        
        // Set food type indicator color (green for veg, red for non-veg)
        int indicatorResId = "veg".equalsIgnoreCase(item.getType()) ? 
                R.drawable.circle_green : R.drawable.circle_red;
        holder.itemTypeIndicator.setBackgroundResource(indicatorResId);
        
        // Set checkbox state without triggering listener
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(item.isSelected());
        
        // Show/hide quantity controls based on selection
        holder.layoutQuantity.setVisibility(item.isSelected() ? View.VISIBLE : View.GONE);
        holder.tvQuantity.setText(String.valueOf(Math.max(1, item.getQuantity())));
        
        // Set checkbox listener
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            item.setSelected(isChecked);
            item.setQuantity(isChecked ? Math.max(1, item.getQuantity()) : 0);
            holder.layoutQuantity.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            listener.onItemSelected(item, isChecked);
        });
        
        // Set quantity control listeners
        holder.btnPlus.setOnClickListener(v -> {
            int newQuantity = item.getQuantity() + 1;
            item.setQuantity(newQuantity);
            holder.tvQuantity.setText(String.valueOf(newQuantity));
            listener.onQuantityChanged(item, newQuantity);
        });
        
        holder.btnMinus.setOnClickListener(v -> {
            int newQuantity = Math.max(1, item.getQuantity() - 1);
            item.setQuantity(newQuantity);
            holder.tvQuantity.setText(String.valueOf(newQuantity));
            listener.onQuantityChanged(item, newQuantity);
        });
    }
    
    @Override
    public int getItemCount() {
        return menuItems.size();
    }
    
    public void updateData(List<MenuItemData> newItems) {
        this.menuItems = newItems;
        notifyDataSetChanged();
    }
    
    public List<MenuItemData> getSelectedItems() {
        List<MenuItemData> selectedItems = new ArrayList<>();
        for (MenuItemData item : menuItems) {
            if (item.isSelected() && item.getQuantity() > 0) {
                selectedItems.add(item);
            }
        }
        return selectedItems;
    }
    
    public double calculateTotalPrice() {
        double total = 0.0;
        for (MenuItemData item : menuItems) {
            if (item.isSelected()) {
                total += item.getPrice() * item.getQuantity();
            }
        }
        return total;
    }
    
    static class MenuViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemName, tvPrice, tvQuantity;
        View itemTypeIndicator;
        CheckBox checkBox;
        LinearLayout layoutQuantity;
        ImageButton btnPlus, btnMinus;
        
        MenuViewHolder(View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            itemTypeIndicator = itemView.findViewById(R.id.itemTypeIndicator);
            checkBox = itemView.findViewById(R.id.checkBox);
            layoutQuantity = itemView.findViewById(R.id.layoutQuantity);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
}
