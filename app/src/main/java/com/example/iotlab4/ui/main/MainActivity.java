package com.example.iotlab4.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.iotlab4.databinding.ActivityMainBinding;
import com.example.iotlab4.ui.app.AppActivity;
import com.example.iotlab4.util.NetworkUtils;

public class MainActivity extends AppCompatActivity {

    // LLM: Se uso asistencia para generar codigo siguiendo lo visto en clase.
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.buttonIngresar.setOnClickListener(view -> {
            if (NetworkUtils.hasConnection(this)) {
                startActivity(new Intent(this, AppActivity.class));
            } else {
                showNoConnectionDialog();
            }
        });

        if (!NetworkUtils.hasConnection(this)) {
            showNoConnectionDialog();
        }
    }

    private void showNoConnectionDialog() {
        new AlertDialog.Builder(this)
                .setTitle(getString(com.example.iotlab4.R.string.no_connection_title))
                .setMessage(getString(com.example.iotlab4.R.string.no_connection_message))
                .setPositiveButton(getString(com.example.iotlab4.R.string.open_settings),
                        (dialog, which) -> startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)))
                .setNegativeButton(getString(com.example.iotlab4.R.string.cancel), null)
                .show();
    }
}

