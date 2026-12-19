package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.model.CompanyResponse;
import com.example.kursinis_app.model.CompanySummary;
import com.example.kursinis_app.model.ServiceResponse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchServicesActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";
    private static final String[] TYPES = {"Visi tipai", "VETERINARY", "GROOMING", "WALKING",
            "PET_SITTING", "BOARDING", "TRAINING", "OTHER"};
    private static final String[] SPECIES = {"Visos rūšys", "DOG", "CAT", "BIRD",
            "RABBIT", "FISH", "OTHER"};

    private List<ServiceResponse> allServices = new ArrayList<>();
    private final List<CompanyResponse> allCompanies = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_search_services);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.search_services_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        ((Spinner) findViewById(R.id.filter_type)).setAdapter(
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, TYPES));
        ((Spinner) findViewById(R.id.filter_species)).setAdapter(
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, SPECIES));

        Button searchButton = findViewById(R.id.search_button);
        searchButton.setOnClickListener(v -> renderServices());

        loadServices();
    }

    private void loadServices() {
        TextView status = findViewById(R.id.services_status);
        status.setText("Kraunama…");

        ApiClient.getApiService().getCompanies().enqueue(new Callback<List<CompanyResponse>>() {
            @Override
            public void onResponse(Call<List<CompanyResponse>> call, Response<List<CompanyResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allCompanies.clear();
                    allCompanies.addAll(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<CompanyResponse>> call, Throwable t) {
                Log.e(TAG, "Request failed loading companies", t);
            }
        });

        ApiClient.getApiService().getServices().enqueue(new Callback<List<ServiceResponse>>() {
            @Override
            public void onResponse(Call<List<ServiceResponse>> call, Response<List<ServiceResponse>> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (!response.isSuccessful()) {
                    if (response.code() == 401) {
                        SessionController.end();
                        goToLogin();
                        return;
                    }
                    Log.e(TAG, "HTTP " + response.code() + " loading services");
                    status.setText("Nepavyko užkrauti duomenų.");
                    return;
                }

                List<ServiceResponse> services = response.body();
                if (services == null || services.isEmpty()) {
                    status.setText("Nėra duomenų.");
                    return;
                }

                allServices = services;
                renderServices();
            }

            @Override
            public void onFailure(Call<List<ServiceResponse>> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    status.setText("Nepavyko užkrauti duomenų.");
                }
            }
        });
    }

    private void renderServices() {
        TextView status = findViewById(R.id.services_status);
        LinearLayout list = findViewById(R.id.services_list);
        list.removeAllViews();

        String query = ((EditText) findViewById(R.id.search_query)).getText().toString()
                .trim().toLowerCase(Locale.ROOT);
        String type = (String) ((Spinner) findViewById(R.id.filter_type)).getSelectedItem();
        String species = (String) ((Spinner) findViewById(R.id.filter_species)).getSelectedItem();
        String city = ((EditText) findViewById(R.id.filter_city)).getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        List<ServiceResponse> visible = new ArrayList<>();
        for (ServiceResponse service : allServices) {
            if (!query.isEmpty()
                    && !service.getName().toLowerCase(Locale.ROOT).contains(query)
                    && (service.getDescription() == null
                    || !service.getDescription().toLowerCase(Locale.ROOT).contains(query))) {
                continue;
            }
            if (type != null && !type.equals(TYPES[0]) && !type.equals(service.getType())) {
                continue;
            }
            if (!city.isEmpty()
                    && (service.getCompany() == null
                    || service.getCompany().getCity() == null
                    || !service.getCompany().getCity().toLowerCase(Locale.ROOT).contains(city))) {
                continue;
            }
            if (species != null && !species.equals(SPECIES[0])
                    && (service.getSpecies() == null
                    || !service.getSpecies().contains(species))) {
                continue;
            }
            visible.add(service);
        }

        if (((CheckBox) findViewById(R.id.sort_by_rating)).isChecked()) {
            final List<ServiceResponse> sorted = new ArrayList<>(visible);
            Collections.sort(sorted, (a, b) -> Double.compare(
                    companyRating(b.getCompany()), companyRating(a.getCompany())));
            visible = sorted;
        }

        if (visible.isEmpty()) {
            status.setText("Nėra duomenų.");
            return;
        }

        status.setText("Rasta: " + visible.size());
        for (ServiceResponse service : visible) {
            CompanySummary company = service.getCompany();
            String companyName = company != null ? company.getName() : "";
            String text = service.getName() + " (" + service.getType() + "), "
                    + service.getDurationMinutes() + " min · " + companyName;
            if (service.getDescription() != null && !service.getDescription().isEmpty()) {
                text += "\n" + service.getDescription();
            }
            list.addView(item(text, v -> {
                Intent intent = new Intent(this, ServiceDetailActivity.class);
                intent.putExtra(ServiceDetailActivity.EXTRA_SERVICE_ID, service.getId());
                startActivity(intent);
            }));
        }
    }

    private double companyRating(CompanySummary company) {
        if (company == null) {
            return 0;
        }
        for (CompanyResponse response : allCompanies) {
            if (matches(response, company)) {
                return response.getAverageRating();
            }
        }
        return 0;
    }

    private boolean matches(CompanyResponse full, CompanySummary summary) {
        return full.getName() != null && full.getName().equals(summary.getName())
                && full.getCity() != null && full.getCity().equals(summary.getCity());
    }

    private TextView item(String text, android.view.View.OnClickListener click) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(16);
        view.setPadding(0, 12, 0, 12);
        view.setClickable(true);
        view.setOnClickListener(click);
        return view;
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
