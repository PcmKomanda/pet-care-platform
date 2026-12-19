package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.model.PasswordChangeRequest;
import com.example.kursinis_app.model.ProfileUpdateRequest;
import com.example.kursinis_app.model.UserResponse;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settings_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        UserResponse me = SessionController.getUser();
        if (me != null) {
            ((EditText) findViewById(R.id.settings_fullName)).setText(me.getFullName());
            ((EditText) findViewById(R.id.settings_email)).setText(me.getEmail());
        }

        Button saveProfile = findViewById(R.id.save_profile_button);
        saveProfile.setOnClickListener(v -> saveProfile());

        Button changePassword = findViewById(R.id.change_password_button);
        changePassword.setOnClickListener(v -> changePassword());
    }

    private void saveProfile() {
        String fullName = text(R.id.settings_fullName);
        String email = text(R.id.settings_email);

        if (fullName.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Trūksta duomenų.", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiClient.getApiService().updateProfile(new ProfileUpdateRequest(fullName, email))
                .enqueue(new Callback<UserResponse>() {
                    @Override
                    public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (!response.isSuccessful()) {
                            if (response.code() == 401) {
                                SessionController.end();
                                goToLogin();
                                return;
                            }
                            Log.e(TAG, "HTTP " + response.code() + " saving profile");
                            Toast.makeText(SettingsActivity.this, "Nepavyko išsaugoti.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        UserResponse updated = response.body();
                        if (updated != null) {
                            SessionController.setUser(updated);
                        }
                        Toast.makeText(SettingsActivity.this, "Išsaugota.",
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(Call<UserResponse> call, Throwable t) {
                        Log.e(TAG, "Request failed", t);
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(SettingsActivity.this, "Nepavyko išsaugoti.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void changePassword() {
        String currentPassword = text(R.id.settings_current_password);
        String newPassword = text(R.id.settings_new_password);

        if (currentPassword.isEmpty() || newPassword.isEmpty()) {
            Toast.makeText(this, "Trūksta duomenų.", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiClient.getApiService()
                .changePassword(new PasswordChangeRequest(currentPassword, newPassword))
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (!response.isSuccessful()) {
                            if (response.code() == 401) {
                                SessionController.end();
                                goToLogin();
                                return;
                            }
                            Log.e(TAG, "HTTP " + response.code() + " changing password");
                            Toast.makeText(SettingsActivity.this, "Nepavyko išsaugoti.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        ((EditText) findViewById(R.id.settings_current_password)).setText(null);
                        ((EditText) findViewById(R.id.settings_new_password)).setText(null);
                        Toast.makeText(SettingsActivity.this, "Slaptažodis pakeistas.",
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Log.e(TAG, "Request failed", t);
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(SettingsActivity.this, "Nepavyko išsaugoti.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private String text(int viewId) {
        return ((EditText) findViewById(viewId)).getText().toString().trim();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
