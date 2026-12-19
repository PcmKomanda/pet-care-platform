package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.api.ApiService;
import com.example.kursinis_app.model.UserResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OwnerActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_owner);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.owner_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button logoutButton = findViewById(R.id.logout_button);
        logoutButton.setOnClickListener(v -> {
            SessionController.end();
            goToLogin();
        });

        findViewById(R.id.my_pets_button).setOnClickListener(v ->
                startActivity(new Intent(this, MyPetsActivity.class)));
        findViewById(R.id.companies_button).setOnClickListener(v ->
                startActivity(new Intent(this, CompaniesActivity.class)));
        findViewById(R.id.search_services_button).setOnClickListener(v ->
                startActivity(new Intent(this, SearchServicesActivity.class)));
        findViewById(R.id.my_reservations_button).setOnClickListener(v ->
                startActivity(new Intent(this, MyReservationsActivity.class)));
        findViewById(R.id.reviews_button).setOnClickListener(v ->
                startActivity(new Intent(this, ReviewsActivity.class)));
        findViewById(R.id.messages_button).setOnClickListener(v ->
                startActivity(new Intent(this, MessagesActivity.class)));
        findViewById(R.id.settings_button).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        loadCurrentUser();
    }

    private void loadCurrentUser() {
        TextView userText = findViewById(R.id.logged_in_user);
        userText.setText("Kraunama…");

        ApiService apiService = ApiClient.getApiService();
        apiService.getCurrentUser().enqueue(new Callback<UserResponse>() {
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
                    Log.e(TAG, "HTTP " + response.code() + " loading user");
                    Toast.makeText(OwnerActivity.this, "Nepavyko užkrauti duomenų.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                UserResponse me = response.body();
                if (me == null) {
                    Toast.makeText(OwnerActivity.this, "Nepavyko užkrauti duomenų.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                SessionController.setUser(me);
                userText.setText("Prisijungta kaip " + me.getUsername()
                        + "\n" + me.getFullName()
                        + "\n" + me.getEmail());
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(OwnerActivity.this, "Nepavyko užkrauti duomenų.",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
