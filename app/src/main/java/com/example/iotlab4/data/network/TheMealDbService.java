package com.example.iotlab4.data.network;

import com.example.iotlab4.data.model.CategoryResponse;
import com.example.iotlab4.data.model.MealDetailResponse;
import com.example.iotlab4.data.model.MealsResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TheMealDbService {

    @GET("categories.php")
    Call<CategoryResponse> getCategories();

    @GET("filter.php")
    Call<MealsResponse> getMealsByCategory(@Query("c") String category);

    @GET("filter.php")
    Call<MealsResponse> getMealsByIngredient(@Query("i") String ingredient);

    @GET("lookup.php")
    Call<MealDetailResponse> getMealDetail(@Query("i") String mealId);

    @GET("random.php")
    Call<MealDetailResponse> getRandomMeal();
}

