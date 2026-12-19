package com.example.kursinis_app;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.model.PetResponse;
import com.example.kursinis_app.model.ReservationRequest;
import com.example.kursinis_app.model.TimeSlotResponse;
import com.example.kursinis_app.model.UserResponse;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ServiceDetailActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    public static final String EXTRA_SERVICE_ID = "service_id";
    public static final String EXTRA_SERVICE_NAME = "service_name";
    public static final String EXTRA_SERVICE_INFO = "service_info";

    private int serviceId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_service_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.service_detail_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        serviceId = getIntent().getIntExtra(EXTRA_SERVICE_ID, -1);
        if (serviceId == -1) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.service_name))
                .setText(getIntent().getStringExtra(EXTRA_SERVICE_NAME));
        ((TextView) findViewById(R.id.service_info))
                .setText(getIntent().getStringExtra(EXTRA_SERVICE_INFO));

        loadSlots();
    }

    private void loadSlots() {
        TextView status = findViewById(R.id.slots_status);
        LinearLayout list = findViewById(R.id.slots_list);
        status.setText("Kraunama…");

        ApiClient.getApiService().getTimeSlots(serviceId)
                .enqueue(new Callback<List<TimeSlotResponse>>() {
                    @Override
                    public void onResponse(Call<List<TimeSlotResponse>> call,
                                           Response<List<TimeSlotResponse>> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (!response.isSuccessful()) {
                            if (response.code() == 401) {
                                SessionController.end();
                                goToLogin();
                                return;
                            }
                            Log.e(TAG, "HTTP " + response.code() + " loading time slots");
                            status.setText("Nepavyko užkrauti duomenų.");
                            return;
                        }

                        List<TimeSlotResponse> slots = response.body();
                        if (slots == null || slots.isEmpty()) {
                            status.setText("Nėra duomenų.");
                            return;
                        }

                        status.setText(null);
                        for (TimeSlotResponse slot : slots) {
                            String text = shortDate(slot.getStartDateTime()) + " · "
                                    + slot.getPrice() + " € · "
                                    + (slot.isAvailable()
                                    ? "Laisvų vietų: " + slot.getFreePlaces()
                                    : "Užimta");
                            TextView item = new TextView(ServiceDetailActivity.this);
                            item.setText(text);
                            item.setTextSize(16);
                            item.setPadding(0, 12, 0, 12);
                            if (slot.isAvailable()) {
                                item.setClickable(true);
                                item.setOnClickListener(v -> pickPetAndBook(slot));
                            }
                            list.addView(item);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<TimeSlotResponse>> call, Throwable t) {
                        Log.e(TAG, "Request failed", t);
                        if (!isFinishing() && !isDestroyed()) {
                            status.setText("Nepavyko užkrauti duomenų.");
                        }
                    }
                });
    }

    private void pickPetAndBook(TimeSlotResponse slot) {
        ApiClient.getApiService().getMyPets().enqueue(new Callback<List<PetResponse>>() {
            @Override
            public void onResponse(Call<List<PetResponse>> call, Response<List<PetResponse>> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                List<PetResponse> pets = response.body();
                if (pets == null || pets.isEmpty()) {
                    Toast.makeText(ServiceDetailActivity.this,
                            "Pirmiausia prisiregistruokite augintinį.",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                String[] names = new String[pets.size()];
                for (int i = 0; i < pets.size(); i++) {
                    names[i] = pets.get(i).getName();
                }

                new AlertDialog.Builder(ServiceDetailActivity.this)
                        .setTitle("Kuriam augintiniui rezervuoti?")
                        .setItems(names, (dialog, which) ->
                                book(pets.get(which), slot))
                        .show();
            }

            @Override
            public void onFailure(Call<List<PetResponse>> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(ServiceDetailActivity.this,
                            "Nepavyko užkrauti duomenų.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void book(PetResponse pet, TimeSlotResponse slot) {
        ApiClient.getApiService()
                .createReservation(new ReservationRequest(pet.getId(), slot.getId()))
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
                            Log.e(TAG, "HTTP " + response.code() + " booking");
                            Toast.makeText(ServiceDetailActivity.this,
                                    "Nepavyko rezervuoti.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Toast.makeText(ServiceDetailActivity.this,
                                "Rezervacija sukurta.", Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Log.e(TAG, "Request failed", t);
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(ServiceDetailActivity.this,
                                    "Nepavyko rezervuoti.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private String shortDate(String iso) {
        if (iso == null || iso.length() < 16) {
            return iso == null ? "" : iso;
        }
        return iso.substring(0, 16).replace('T', ' ');
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
