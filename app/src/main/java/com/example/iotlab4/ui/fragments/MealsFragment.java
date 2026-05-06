package com.example.iotlab4.ui.fragments;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.text.TextUtils;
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
import com.example.iotlab4.data.model.MealDetailResponse;
import com.example.iotlab4.data.model.MealsResponse;
import com.example.iotlab4.data.network.RetrofitClient;
import com.example.iotlab4.data.network.TheMealDbService;
import com.example.iotlab4.databinding.FragmentMealsBinding;
import com.example.iotlab4.ui.adapters.MealsAdapter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MealsFragment extends Fragment implements SensorEventListener {

    private static final float SHAKE_THRESHOLD = 4.0f;
    private static final long SHAKE_INTERVAL_MS = 1200;

    private FragmentMealsBinding binding;
    private MealsAdapter adapter;
    private TheMealDbService service;
    private SensorManager sensorManager;
    private long lastShakeTime;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMealsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        service = RetrofitClient.getInstance().create(TheMealDbService.class);
        sensorManager = (SensorManager) requireContext().getSystemService(SensorManager.class);

        adapter = new MealsAdapter(meal -> {
            NavDirections action = MealsFragmentDirections
                    .actionMealsFragmentToRecipeFragment(meal.getId());
            NavHostFragment.findNavController(this).navigate(action);
        });

        binding.recyclerMeals.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerMeals.setAdapter(adapter);

        String categoryName = "";
        Bundle args = getArguments();
        if (args != null) {
            categoryName = MealsFragmentArgs.fromBundle(args).getCategoryName();
        }
        if (!TextUtils.isEmpty(categoryName)) {
            binding.editIngredient.setText(categoryName);
            loadMealsByCategory(categoryName);
        }

        binding.buttonSearchIngredient.setOnClickListener(v -> {
            String ingredient = binding.editIngredient.getText().toString().trim();
            if (ingredient.isEmpty()) {
                Toast.makeText(getContext(), R.string.hint_ingredient, Toast.LENGTH_SHORT).show();
            } else {
                loadMealsByIngredient(ingredient);
            }
        });
    }

    private void loadMealsByCategory(String category) {
        service.getMealsByCategory(category).enqueue(mealsCallback());
    }

    private void loadMealsByIngredient(String ingredient) {
        service.getMealsByIngredient(ingredient).enqueue(mealsCallback());
    }

    private Callback<MealsResponse> mealsCallback() {
        return new Callback<MealsResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealsResponse> call,
                                   @NonNull Response<MealsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setMeals(response.body().getMeals());
                    boolean empty = response.body().getMeals() == null
                            || response.body().getMeals().isEmpty();
                    binding.textEmptyMeals.setVisibility(empty ? View.VISIBLE : View.GONE);
                } else {
                    binding.textEmptyMeals.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), R.string.error_fetch, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<MealsResponse> call, @NonNull Throwable t) {
                binding.textEmptyMeals.setVisibility(View.VISIBLE);
                Toast.makeText(getContext(), R.string.error_fetch, Toast.LENGTH_SHORT).show();
            }
        };
    }

    private void requestRandomMeal() {
        service.getRandomMeal().enqueue(new Callback<MealDetailResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealDetailResponse> call,
                                   @NonNull Response<MealDetailResponse> response) {
                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getMeals() != null
                        && !response.body().getMeals().isEmpty()) {
                    String id = response.body().getMeals().get(0).getId();
                    NavDirections action = MealsFragmentDirections
                            .actionMealsFragmentToRecipeFragment(id);
                    NavHostFragment.findNavController(MealsFragment.this).navigate(action);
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

    @Override
    public void onResume() {
        super.onResume();
        if (sensorManager != null) {
            Sensor accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accelerometer != null) {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            float magnitude = (float) Math.sqrt(x * x + y * y + z * z);
            float delta = Math.abs(magnitude - SensorManager.GRAVITY_EARTH);
            long now = System.currentTimeMillis();
            if (delta > SHAKE_THRESHOLD && now - lastShakeTime > SHAKE_INTERVAL_MS) {
                lastShakeTime = now;
                requestRandomMeal();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No se requiere
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
