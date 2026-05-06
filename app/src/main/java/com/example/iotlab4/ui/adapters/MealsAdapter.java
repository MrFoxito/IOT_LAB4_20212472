package com.example.iotlab4.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.iotlab4.data.model.MealSummary;
import com.example.iotlab4.databinding.ItemMealBinding;
import com.example.iotlab4.util.ImageLoader;

import java.util.ArrayList;
import java.util.List;

public class MealsAdapter extends RecyclerView.Adapter<MealsAdapter.MealViewHolder> {

    public interface OnMealClick {
        void onClick(MealSummary meal);
    }

    private final List<MealSummary> meals = new ArrayList<>();
    private final OnMealClick listener;

    public MealsAdapter(OnMealClick listener) {
        this.listener = listener;
    }

    public void setMeals(List<MealSummary> items) {
        meals.clear();
        if (items != null) {
            meals.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemMealBinding binding = ItemMealBinding.inflate(inflater, parent, false);
        return new MealViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        MealSummary meal = meals.get(position);
        holder.binding.textMealName.setText(meal.getName());
        holder.binding.textMealId.setText(meal.getId());
        ImageLoader.loadImage(meal.getThumbnail(), holder.binding.imageMealItem);
        holder.binding.getRoot().setOnClickListener(v -> listener.onClick(meal));
    }

    @Override
    public int getItemCount() {
        return meals.size();
    }

    static class MealViewHolder extends RecyclerView.ViewHolder {

        final ItemMealBinding binding;

        MealViewHolder(ItemMealBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

