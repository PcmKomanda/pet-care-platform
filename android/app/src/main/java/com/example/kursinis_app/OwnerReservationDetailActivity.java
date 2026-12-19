package com.example.kursinis_app;

import android.app.AlertDialog;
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
import com.example.kursinis_app.model.CompanySummary;
import com.example.kursinis_app.model.PetResponse;
import com.example.kursinis_app.model.ReservationResponse;
import com.example.kursinis_app.model.ServiceSummary;
import com.example.kursinis_app.model.TimeSlotSummary;
import com.example.kursinis_app.model.UserResponse;

import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OwnerReservationDetailActivity extends AppCompatActivity {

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
        setContentView(R.layout.activity_owner_reservation_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.owner_reservation_screen), (v, insets) -> {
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

        findViewById(R.id.messages_button).setOnClickListener(v -> openMessages());
        findViewById(R.id.cancel_button).setOnClickListener(v -> cancelReservation());
        findViewById(R.id.review_button).setOnClickListener(v -> chooseReviewTarget());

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
                            Toast.makeText(OwnerReservationDetailActivity.this,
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
                            Toast.makeText(OwnerReservationDetailActivity.this,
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
        UserResponse caretaker = reservation.getCaretaker();

        String info = reservation.getStatus() + " · "
                + String.format(Locale.US, "%.2f", reservation.getBookedPrice()) + " €";
        if (service != null) {
            info += "\n" + service.getName() + " (" + service.getType() + ")";
        }
        if (slot != null) {
            info += "\n" + shortDate(slot.getStartDateTime());
        }
        if (pet != null) {
            info += "\nAugintinis: " + pet.getName();
        }
        info += "\nPrižiūrėtojas: "
                + (caretaker != null ? caretaker.getUsername() : "nepriskirtas");
        if (reservation.getCancellationReason() != null
                && !reservation.getCancellationReason().isEmpty()) {
            info += "\nAtšaukimo priežastis: " + reservation.getCancellationReason();
        }

        ((TextView) findViewById(R.id.reservation_info)).setText(info);

        boolean cancellable = "PENDING".equals(reservation.getStatus())
                || "CONFIRMED".equals(reservation.getStatus());
        findViewById(R.id.cancel_button).setVisibility(cancellable ? Button.VISIBLE : Button.GONE);

        findViewById(R.id.review_button).setVisibility(
                "COMPLETED".equals(reservation.getStatus()) ? Button.VISIBLE : Button.GONE);
    }

    private void openMessages() {
        Intent intent = new Intent(this, MessageThreadActivity.class);
        intent.putExtra(MessageThreadActivity.EXTRA_RESERVATION_ID, reservationId);
        UserResponse caretaker = reservation != null ? reservation.getCaretaker() : null;
        intent.putExtra(MessageThreadActivity.EXTRA_RECEIVER_ID,
                caretaker != null ? caretaker.getId() : 0);
        startActivity(intent);
    }

    private void chooseReviewTarget() {
        UserResponse caretaker = reservation != null ? reservation.getCaretaker() : null;
        TimeSlotSummary slot = reservation.getTimeSlot();
        ServiceSummary service = slot != null ? slot.getService() : null;
        CompanySummary company = service != null ? service.getCompany() : null;

        if (caretaker == null && company == null) {
            Toast.makeText(this, "Nėra ką vertinti.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (caretaker != null && company != null) {
            new AlertDialog.Builder(this)
                    .setTitle("Ką norite įvertinti?")
                    .setItems(new String[]{
                            "Prižiūrėtoją (" + caretaker.getUsername() + ")",
                            "Įmonę (" + company.getName() + ")"},
                            (dialog, which) -> {
                                if (which == 0) {
                                    openReview(caretaker.getId(), null,
                                            "Prižiūrėtojo " + caretaker.getUsername()
                                                    + " įvertinimas");
                                } else {
                                    openReview(null, company.getId(),
                                            "Įmonės " + company.getName() + " įvertinimas");
                                }
                            })
                    .show();
            return;
        }

        if (caretaker != null) {
            openReview(caretaker.getId(), null,
                    "Prižiūrėtojo " + caretaker.getUsername() + " įvertinimas");
        } else {
            openReview(null, company.getId(),
                    "Įmonės " + company.getName() + " įvertinimas");
        }
    }

    private void openReview(Integer targetUserId, Integer targetCompanyId, String title) {
        Intent intent = new Intent(this, WriteReviewActivity.class);
        intent.putExtra(WriteReviewActivity.EXTRA_RESERVATION_ID, reservationId);
        intent.putExtra(WriteReviewActivity.EXTRA_TARGET_USER_ID, targetUserId);
        intent.putExtra(WriteReviewActivity.EXTRA_TARGET_COMPANY_ID, targetCompanyId);
        intent.putExtra(WriteReviewActivity.EXTRA_TITLE, title);
        startActivity(intent);
    }

    private void cancelReservation() {
        ApiClient.getApiService().cancelReservation(reservationId)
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
                            Log.e(TAG, "HTTP " + response.code() + " cancelling");
                            Toast.makeText(OwnerReservationDetailActivity.this,
                                    "Nepavyko atšaukti.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Toast.makeText(OwnerReservationDetailActivity.this,
                                "Rezervacija atšaukta.", Toast.LENGTH_SHORT).show();
                        loadReservation();
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Log.e(TAG, "Request failed", t);
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(OwnerReservationDetailActivity.this,
                                    "Nepavyko atšaukti.", Toast.LENGTH_SHORT).show();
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
