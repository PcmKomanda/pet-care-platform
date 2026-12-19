package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.api.ApiService;
import com.example.kursinis_app.model.LoginRequest;
import com.example.kursinis_app.model.RegisterRequest;
import com.example.kursinis_app.model.UserResponse;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        RadioGroup radioGroup = findViewById(R.id.radio_group);

        LinearLayout loginInputs = findViewById(R.id.login_inputs);
        LinearLayout registerInputs = findViewById(R.id.register_inputs);

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radio_button_login) {
                loginInputs.setVisibility(View.VISIBLE);
                registerInputs.setVisibility(View.GONE);
            } else if (checkedId == R.id.radio_button_register) {
                loginInputs.setVisibility(View.GONE);
                registerInputs.setVisibility(View.VISIBLE);
            }
        });

        ApiService apiService = ApiClient.getApiService();

        Button loginButton = findViewById(R.id.login_button);
        Button registerButton = findViewById(R.id.register_button);

        loginButton.setOnClickListener(v -> {
            String username = text(R.id.username);
            String password = text(R.id.password);

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Trūksta duomenų.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            submitAuth(apiService.login(new LoginRequest(username, password)));
        });

        registerButton.setOnClickListener(v -> {
            String username = text(R.id.register_username);
            String fullName = text(R.id.register_fullName);
            String email = text(R.id.register_email);
            String password = text(R.id.register_password);

            if (username.isEmpty() || fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Trūksta duomenų.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            submitAuth(apiService.register(new RegisterRequest(username, fullName, email, password)));
        });

    }

    private String text(int viewId) {
        return ((EditText) findViewById(viewId)).getText().toString();
    }

    private void submitAuth(Call<ResponseBody> call) {
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (!response.isSuccessful()) {
                    String error = errorMessage(response);
                    Log.e(TAG, "HTTP " + response.code() + ": " + error);
                    Toast.makeText(LoginActivity.this, "Klaida: " + error,
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                ResponseBody body = response.body();
                if (body == null) {
                    Toast.makeText(LoginActivity.this, "Klaida.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                String token;
                try (ResponseBody tokenBody = body) {
                    token = tokenBody.string().trim();
                } catch (IOException e) {
                    Log.e(TAG, "Failed to read auth response", e);
                    Toast.makeText(LoginActivity.this, "Klaida.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (token.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Klaida.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                SessionController.start(token);
                loadCurrentUser();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Request failed", t);

                Toast.makeText(
                        LoginActivity.this,
                        "Connection error: " + t.getClass().getSimpleName()
                                + ": " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void loadCurrentUser() {
        ApiClient.getApiService().getCurrentUser().enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (!response.isSuccessful()) {
                    if (response.code() == 401) {
                        SessionController.end();
                    }
                    Log.e(TAG, "HTTP " + response.code() + " loading user");
                    Toast.makeText(LoginActivity.this, "Nepavyko užkrauti duomenų.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                UserResponse me = response.body();
                if (me == null) {
                    Toast.makeText(LoginActivity.this, "Nepavyko užkrauti duomenų.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                SessionController.setUser(me);
                openHomeScreen(me.getRole());
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                Toast.makeText(
                        LoginActivity.this,
                        "Connection error: " + t.getClass().getSimpleName()
                                + ": " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void openHomeScreen(String role) {
        boolean isStaff = "CARETAKER".equals(role)
                || "COMPANY_MANAGER".equals(role)
                || "ADMIN".equals(role);

        Class<?> target = isStaff ? CaretakerActivity.class : OwnerActivity.class;

        startActivity(new Intent(LoginActivity.this, target));
        finish();
    }

    private static String errorMessage(Response<?> response) {
        ResponseBody errorBody = response.errorBody();
        if (errorBody != null) {
            try (ResponseBody readable = errorBody) {
                String message = readable.string().trim();
                if (!message.isEmpty()) {
                    return message;
                }
            } catch (IOException ignored) {
                // Nothing readable, fall back to the status code.
            }
        }
        return "HTTP " + response.code();
    }
}
