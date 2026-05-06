package com.example.iotlab4.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class MealsResponse {

    @SerializedName("meals")
    private List<MealSummary> meals;

    public List<MealSummary> getMeals() {
        return meals;
    }
}

