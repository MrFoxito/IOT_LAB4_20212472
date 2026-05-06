package com.example.iotlab4.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.iotlab4.data.model.Category;
import com.example.iotlab4.databinding.ItemCategoryBinding;
import com.example.iotlab4.util.ImageLoader;

import java.util.ArrayList;
import java.util.List;

public class CategoriesAdapter extends RecyclerView.Adapter<CategoriesAdapter.CategoryViewHolder> {

    public interface OnCategoryClick {
        void onClick(Category category);
    }

    private final List<Category> categories = new ArrayList<>();
    private final OnCategoryClick listener;

    public CategoriesAdapter(OnCategoryClick listener) {
        this.listener = listener;
    }

    public void setCategories(List<Category> items) {
        categories.clear();
        if (items != null) {
            categories.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(inflater, parent, false);
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.binding.textCategoryName.setText(category.getName());
        ImageLoader.loadImage(category.getThumbnail(), holder.binding.imageCategory);
        holder.binding.getRoot().setOnClickListener(v -> listener.onClick(category));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {

        final ItemCategoryBinding binding;

        CategoryViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

