package com.example.catring.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catring.R;
import com.example.catring.model.MenuItemData;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ManageMenuAdapter extends RecyclerView.Adapter<ManageMenuAdapter.ViewHolder> {

    private Context context;
    private List<MenuItemData> menuItems;
    private MenuItemActionListener listener;
    private NumberFormat currencyFormatter;

    public interface MenuItemActionListener {
        void onEditItem(MenuItemData item);
        void onDeleteItem(MenuItemData item);
    }

    public ManageMenuAdapter(Context context, List<MenuItemData> menuItems, MenuItemActionListener listener) {
        this.context = context;
        this.menuItems = menuItems;
        this.listener = listener;
        this.currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_manage_menu, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MenuItemData menuItem = menuItems.get(position);
        holder.tvItemName.setText(menuItem.getName());
        holder.tvItemPrice.setText(currencyFormatter.format(menuItem.getPrice()));
        
        // Set food type indicator
        String type = menuItem.getType();
        if ("veg".equalsIgnoreCase(type)) {
            holder.tvItemType.setText("Vegetarian");
            holder.tvItemType.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else if ("non_veg".equalsIgnoreCase(type)) {
            holder.tvItemType.setText("Non-Vegetarian");
            holder.tvItemType.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        } else {
            holder.tvItemType.setText("Mixed");
            holder.tvItemType.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditItem(menuItem);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteItem(menuItem);
            }
        });
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemName;
        TextView tvItemPrice;
        TextView tvItemType;
        ImageButton btnEdit;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvItemPrice = itemView.findViewById(R.id.tvItemPrice);
            tvItemType = itemView.findViewById(R.id.tvItemType);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
