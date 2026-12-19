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
import com.example.kursinis_app.model.PetResponse;
import com.example.kursinis_app.model.ReservationResponse;
import com.example.kursinis_app.model.ServiceSummary;
import com.example.kursinis_app.model.TimeSlotSummary;
import com.example.kursinis_app.model.UserResponse;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CaretakerReservationDetailActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    public static final String EXTRA_RESERVATION_ID = "reservation_id";

    private int reservationId;
    private ReservationResponse reservation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_caretaker_reservation_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.caretaker_reservation_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        reservationId = getIntent().getIntExtra(EXTRA_RESERVATION_ID, -1);
        if (reservationId == -1) {
            finish();
            return;
        }

        findViewById(R.id.start_button).setOnClickListener(v -> statusAction("start"));
        findViewById(R.id.complete_button).setOnClickListener(v -> statusAction("complete"));
        findViewById(R.id.report_button).setOnClickListener(v ->
                startActivity(new Intent(this, ServiceReportActivity.class)
                        .putExtra(ServiceReportActivity.EXTRA_RESERVATION_ID, reservationId)));
        findViewById(R.id.messages_button).setOnClickListener(v -> openMessages());
        findViewById(R.id.review_button).setOnClickListener(v -> openReview());

        loadReservation();
    }

    private void loadReservation() {
        ApiClient.getApiService().getReservation(reservationId)
                .enqueue(new Callback<ReservationResponse>() {
                    @Override
                    public void onResponse(Call<ReservationResponse> call,
                                           Response<ReservationResponse> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (!response.isSuccessful() || response.body() == null) {
                            if (response.code() == 401) {
                                SessionController.end();
                                goToLogin();
                                return;
                            }
                            Log.e(TAG, "HTTP " + response.code() + " loading reservation");
                            Toast.makeText(CaretakerReservationDetailActivity.this,
                                    "Nepavyko užkrauti duomenų.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        reservation = response.body();
                        render();
                    }

                    @Override
                    public void onFailure(Call<ReservationResponse> call, Throwable t) {
                        Log.e(TAG, "Request failed", t);
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(CaretakerReservationDetailActivity.this,
                                    "Nepavyko užkrauti duomenų.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void render() {
        ((TextView) findViewById(R.id.reservation_title))
                .setText("Rezervacija #" + reservation.getId());

        TimeSlotSummary slot = reservation.getTimeSlot();
        ServiceSummary service = slot != null ? slot.getService() : null;
        PetResponse pet = reservation.getPet();
        UserResponse customer = reservation.getCustomer();

        String info = reservation.getStatus() + " · " + reservation.getBookedPrice() + " €";
        if (service != null) {
            info += "\n" + service.getName() + " (" + service.getType() + ")";
        }
        if (slot != null) {
            info += "\n" + shortDate(slot.getStartDateTime());
        }
        if (pet != null) {
            info += "\nAugintinis: " + pet.getName()
                    + " (" + pet.getSpecies() + ", " + pet.getWeight() + " kg)";
        }
        info += "\nKlientas: " + (customer != null ? customer.getUsername() : "");

        ((TextView) findViewById(R.id.reservation_info)).setText(info);

        findViewById(R.id.start_button).setVisibility(
                "CONFIRMED".equals(reservation.getStatus()) ? Button.VISIBLE : Button.GONE);
        findViewById(R.id.complete_button).setVisibility(
                "IN_PROGRESS".equals(reservation.getStatus()) ? Button.VISIBLE : Button.GONE);
        findViewById(R.id.review_button).setVisibility(
                "COMPLETED".equals(reservation.getStatus()) ? Button.VISIBLE : Button.GONE);
    }

    private void statusAction(String action) {
        Call<ResponseBody> call;
        if ("start".equals(action)) {
            call = ApiClient.getApiService().startReservation(reservationId);
        } else {
            call = ApiClient.getApiService().completeReservation(reservationId);
        }

        call.enqueue(new Callback<ResponseBody>() {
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
                    Log.e(TAG, "HTTP " + response.code() + " " + action);
                    Toast.makeText(CaretakerReservationDetailActivity.this,
                            "Nepavyko.", Toast.LENGTH_SHORT).show();
                    return;
                }

                loadReservation();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(CaretakerReservationDetailActivity.this,
                            "Nepavyko.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void openMessages() {
        UserResponse customer = reservation != null ? reservation.getCustomer() : null;
        Intent intent = new Intent(this, MessageThreadActivity.class);
        intent.putExtra(MessageThreadActivity.EXTRA_RESERVATION_ID, reservationId);
        intent.putExtra(MessageThreadActivity.EXTRA_RECEIVER_ID,
                customer != null ? customer.getId() : 0);
        startActivity(intent);
    }

    private void openReview() {
        UserResponse customer = reservation != null ? reservation.getCustomer() : null;
        if (customer == null) {
            Toast.makeText(this, "Nėra ką vertinti.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, WriteReviewActivity.class);
        intent.putExtra(WriteReviewActivity.EXTRA_RESERVATION_ID, reservationId);
        intent.putExtra(WriteReviewActivity.EXTRA_TARGET_USER_ID, customer.getId());
        intent.putExtra(WriteReviewActivity.EXTRA_TITLE,
                "Kliento " + customer.getUsername() + " įvertinimas");
        startActivity(intent);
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
