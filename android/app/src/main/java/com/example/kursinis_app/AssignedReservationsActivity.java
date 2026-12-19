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
import com.example.kursinis_app.model.PetResponse;
import com.example.kursinis_app.model.ReservationResponse;
import com.example.kursinis_app.model.ServiceSummary;
import com.example.kursinis_app.model.TimeSlotSummary;
import com.example.kursinis_app.model.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AssignedReservationsActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_assigned_reservations);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.assigned_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        loadReservations();
    }

    private void loadReservations() {
        TextView status = findViewById(R.id.assigned_status);
        LinearLayout list = findViewById(R.id.assigned_list);
        status.setText("Kraunama…");

        ApiClient.getApiService().getAssignedReservations()
                .enqueue(new Callback<List<ReservationResponse>>() {
                    @Override
                    public void onResponse(Call<List<ReservationResponse>> call,
                                            Response<List<ReservationResponse>> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (!response.isSuccessful()) {
                            if (response.code() == 401) {
                                SessionController.end();
                                goToLogin();
                                return;
                            }
                            Log.e(TAG, "HTTP " + response.code() + " loading assigned");
                            status.setText("Nepavyko užkrauti duomenų.");
                            return;
                        }

                        List<ReservationResponse> reservations = response.body();
                        if (reservations == null || reservations.isEmpty()) {
                            status.setText("Nėra duomenų.");
                            return;
                        }

                        status.setText(null);
                        for (ReservationResponse reservation : reservations) {
                            TextView item = new TextView(AssignedReservationsActivity.this);
                            item.setText(reservationText(reservation));
                            item.setTextSize(16);
                            item.setPadding(0, 12, 0, 12);
                            item.setClickable(true);
                            int id = reservation.getId();
                            item.setOnClickListener(v -> {
                                Intent intent = new Intent(AssignedReservationsActivity.this,
                                        CaretakerReservationDetailActivity.class);
                                intent.putExtra(CaretakerReservationDetailActivity.EXTRA_RESERVATION_ID, id);
                                startActivity(intent);
                            });
                            list.addView(item);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<ReservationResponse>> call, Throwable t) {
                        Log.e(TAG, "Request failed", t);
                        if (!isFinishing() && !isDestroyed()) {
                            status.setText("Nepavyko užkrauti duomenų.");
                        }
                    }
                });
    }

    private String reservationText(ReservationResponse reservation) {
        TimeSlotSummary slot = reservation.getTimeSlot();
        ServiceSummary service = slot != null ? slot.getService() : null;
        PetResponse pet = reservation.getPet();
        UserResponse customer = reservation.getCustomer();

        String serviceName = service != null ? service.getName() : "";
        String petName = pet != null ? pet.getName() : "";
        String customerName = customer != null ? customer.getUsername() : "";
        String start = slot != null ? shortDate(slot.getStartDateTime()) : "";

        return "#" + reservation.getId() + " · " + reservation.getStatus()
                + "\n" + serviceName + " · " + start
                + "\n" + petName + " (" + customerName + ")";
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
