package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.model.CompanyResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CompaniesActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_companies);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.companies_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        loadCompanies();
    }

    private void loadCompanies() {
        TextView status = findViewById(R.id.companies_status);
        LinearLayout list = findViewById(R.id.companies_list);
        status.setText("Kraunama…");

        ApiClient.getApiService().getCompanies().enqueue(new Callback<List<CompanyResponse>>() {
            @Override
            public void onResponse(Call<List<CompanyResponse>> call, Response<List<CompanyResponse>> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (!response.isSuccessful()) {
                    if (response.code() == 401) {
                        SessionController.end();
                        goToLogin();
                        return;
                    }
                    Log.e(TAG, "HTTP " + response.code() + " loading companies");
                    status.setText("Nepavyko užkrauti duomenų.");
                    return;
                }

                List<CompanyResponse> companies = response.body();
                if (companies == null || companies.isEmpty()) {
                    status.setText("Nėra duomenų.");
                    return;
                }

                status.setText(null);
                for (CompanyResponse company : companies) {
                    String text = company.getName() + " — " + company.getAverageRating()
                            + "★, darbuotojų: " + company.getEmployeeCount()
                            + "\n" + company.getCity() + ", " + company.getAddress()
                            + "\n" + company.getPhoneNumber() + " · " + company.getEmail();
                    if (company.getDescription() != null && !company.getDescription().isEmpty()) {
                        text += "\n" + company.getDescription();
                    }
                    list.addView(item(text));
                }
            }

            @Override
            public void onFailure(Call<List<CompanyResponse>> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    status.setText("Nepavyko užkrauti duomenų.");
                }
            }
        });
    }

    private TextView item(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(16);
        view.setPadding(0, 12, 0, 12);
        return view;
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
