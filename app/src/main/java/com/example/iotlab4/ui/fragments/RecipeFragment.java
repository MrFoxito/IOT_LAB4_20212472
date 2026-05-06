package com.example.iotlab4.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.iotlab4.R;
import com.example.iotlab4.data.model.MealDetail;
import com.example.iotlab4.data.model.MealDetailResponse;
import com.example.iotlab4.data.network.RetrofitClient;
import com.example.iotlab4.data.network.TheMealDbService;
import com.example.iotlab4.databinding.FragmentRecipeBinding;
import com.example.iotlab4.util.ImageLoader;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecipeFragment extends Fragment {

    private FragmentRecipeBinding binding;
    private TheMealDbService service;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRecipeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        service = RetrofitClient.getInstance().create(TheMealDbService.class);

        binding.buttonSearchMeal.setOnClickListener(v -> {
            String id = binding.editMealId.getText().toString().trim();
            if (id.isEmpty()) {
                Toast.makeText(getContext(), R.string.hint_meal_id, Toast.LENGTH_SHORT).show();
            } else {
                loadMealDetail(id);
            }
        });

        String mealId = "";
        Bundle args = getArguments();
        if (args != null) {
            mealId = RecipeFragmentArgs.fromBundle(args).getMealId();
        }
        if (!TextUtils.isEmpty(mealId)) {
            binding.editMealId.setText(mealId);
            loadMealDetail(mealId);
        }
    }

    private void loadMealDetail(String id) {
        service.getMealDetail(id).enqueue(new Callback<MealDetailResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealDetailResponse> call,
                                   @NonNull Response<MealDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getMeals() != null
                        && !response.body().getMeals().isEmpty()) {
                    bindMeal(response.body().getMeals().get(0));
                } else {
                    Toast.makeText(getContext(), R.string.error_fetch, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<MealDetailResponse> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), R.string.error_fetch, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindMeal(MealDetail meal) {
        binding.textMealName.setText(meal.getName());
        binding.textMealCategory.setText(getString(R.string.category) + ": " + safe(meal.getCategory()));
        binding.textMealOrigin.setText(getString(R.string.origin) + ": " + safe(meal.getArea()));
        binding.textMealIngredients.setText(getString(R.string.ingredients)
                + ": " + buildIngredients(meal));
        binding.textMealInstructions.setText(getString(R.string.instructions)
                + ": " + safe(meal.getInstructions()));
        ImageLoader.loadImage(meal.getThumbnail(), binding.imageMeal);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String buildIngredients(MealDetail meal) {
        List<String> list = new ArrayList<>();
        addIfNotEmpty(list, meal.getIngredient1());
        addIfNotEmpty(list, meal.getIngredient2());
        addIfNotEmpty(list, meal.getIngredient3());
        addIfNotEmpty(list, meal.getIngredient4());
        addIfNotEmpty(list, meal.getIngredient5());
        if (list.isEmpty()) {
            return "-";
        }
        return TextUtils.join(", ", list);
    }

    private void addIfNotEmpty(List<String> list, String value) {
        if (value != null) {
            String trimmed = value.trim();
            if (!trimmed.isEmpty()) {
                list.add(trimmed);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

