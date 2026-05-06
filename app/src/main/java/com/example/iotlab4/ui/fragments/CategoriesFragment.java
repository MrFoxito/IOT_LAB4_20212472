package com.example.iotlab4.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavDirections;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.iotlab4.R;
import com.example.iotlab4.data.model.CategoryResponse;
import com.example.iotlab4.data.network.RetrofitClient;
import com.example.iotlab4.data.network.TheMealDbService;
import com.example.iotlab4.databinding.FragmentCategoriesBinding;
import com.example.iotlab4.ui.adapters.CategoriesAdapter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriesFragment extends Fragment {

    private FragmentCategoriesBinding binding;
    private CategoriesAdapter adapter;
    private TheMealDbService service;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        service = RetrofitClient.getInstance().create(TheMealDbService.class);

        adapter = new CategoriesAdapter(category -> {
            NavDirections action = CategoriesFragmentDirections
                    .actionCategoriesFragmentToMealsFragment(category.getName());
            NavHostFragment.findNavController(this).navigate(action);
        });

        binding.recyclerCategories.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerCategories.setAdapter(adapter);

        loadCategories();
    }

    private void loadCategories() {
        service.getCategories().enqueue(new Callback<CategoryResponse>() {
            @Override
            public void onResponse(@NonNull Call<CategoryResponse> call,
                                   @NonNull Response<CategoryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setCategories(response.body().getCategories());
                } else {
                    Toast.makeText(getContext(), R.string.error_fetch, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<CategoryResponse> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), R.string.error_fetch, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

