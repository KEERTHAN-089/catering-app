package com.example.catring.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catring.MenuActivity;
import com.example.catring.R;
import com.example.catring.model.Caterer;

import java.util.List;

public class CatererAdapter extends RecyclerView.Adapter<CatererAdapter.ViewHolder> {

    private final Context context;
    private final List<Caterer> catererList;
    private final OnCatererClickListener listener;

    public CatererAdapter(Context context, List<Caterer> catererList) {
        this.context = context;
        this.catererList = catererList;
        this.listener = null;
    }
    
    public CatererAdapter(Context context, List<Caterer> catererList, OnCatererClickListener listener) {
        this.context = context;
        this.catererList = catererList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_caterer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Caterer caterer = catererList.get(position);
        
        holder.tvName.setText(caterer.getName());
        holder.tvDescription.setText(caterer.getDescription());
        
        // Update to use getType instead of getFoodType
        holder.tvFoodType.setText(formatFoodType(caterer.getType()));
        
        // Remove address display since it's not in the model
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCatererClick(caterer);
            } else {
                Intent intent = new Intent(context, MenuActivity.class);
                intent.putExtra("CATERER_ID", caterer.getId());
                intent.putExtra("CATERER_NAME", caterer.getName());
                context.startActivity(intent);
            }
        });
    }
    
    private String formatFoodType(String type) {
        if (type == null) return "Mixed";
        
        switch (type.toLowerCase()) {
            case "veg":
                return "Vegetarian";
            case "non_veg":
                return "Non-Vegetarian";
            default:
                return "Mixed";
        }
    }

    @Override
    public int getItemCount() {
        return catererList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        TextView tvDescription;
        TextView tvFoodType;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCatererName);
            tvDescription = itemView.findViewById(R.id.tvCatererDescription);
            tvFoodType = itemView.findViewById(R.id.tvFoodType);
        }
    }
    
    // Define the interface for click events
    public interface OnCatererClickListener {
        void onCatererClick(Caterer caterer);
    }
}
