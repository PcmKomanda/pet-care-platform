package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.model.ReservationResponse;
import com.example.kursinis_app.model.ServiceReportRequest;
import com.example.kursinis_app.model.ServiceReportResponse;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ServiceReportActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    public static final String EXTRA_RESERVATION_ID = "reservation_id";

    private int reservationId;
    private Integer existingReportId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_service_report);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.service_report_screen), (v, insets) -> {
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

        ((TextView) findViewById(R.id.report_title))
                .setText("Rezervacijos #" + reservationId + " ataskaita");

        Button save = findViewById(R.id.save_report_button);
        save.setOnClickListener(v -> saveReport());

        loadReservationTimes();
        loadExistingReport();
    }

    private void loadReservationTimes() {
        ApiClient.getApiService().getReservation(reservationId)
                .enqueue(new Callback<ReservationResponse>() {
                    @Override
                    public void onResponse(Call<ReservationResponse> call,
                                           Response<ReservationResponse> response) {
                        if (isFinishing() || isDestroyed() || !response.isSuccessful()
                                || response.body() == null) {
                            return;
                        }

                        ReservationResponse reservation = response.body();
                        if (reservation.getTimeSlot() == null) {
                            return;
                        }

                        EditText start = findViewById(R.id.report_start);
                        EditText end = findViewById(R.id.report_end);
                        if (start.length() == 0) {
                            start.setText(shortDate(reservation.getTimeSlot().getStartDateTime()));
                        }
                        if (end.length() == 0) {
                            end.setText(shortDate(reservation.getTimeSlot().getEndDateTime()));
                        }
                    }

                    @Override
                    public void onFailure(Call<ReservationResponse> call, Throwable t) {
                        Log.e(TAG, "Request failed", t);
                    }
                });
    }

    private void loadExistingReport() {
        ApiClient.getApiService().getReportByReservation(reservationId)
                .enqueue(new Callback<ServiceReportResponse>() {
                    @Override
                    public void onResponse(Call<ServiceReportResponse> call,
                                           Response<ServiceReportResponse> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (response.code() == 401) {
                            SessionController.end();
                            goToLogin();
                            return;
                        }

                        if (!response.isSuccessful() || response.body() == null) {
                            // No report yet - the form starts empty.
                            return;
                        }

                        ServiceReportResponse report = response.body();
                        existingReportId = report.getId();
                        ((EditText) findViewById(R.id.report_description))
                                .setText(report.getActivityDescription());
                        ((EditText) findViewById(R.id.report_incident))
                                .setText(report.getIncidentReport());
                        ((EditText) findViewById(R.id.report_behavior))
                                .setText(report.getPetBehaviorNotes());
                        CheckBox fed = findViewById(R.id.report_fed);
                        fed.setChecked(report.isPetFed() != null && report.isPetFed());
                        if (report.getDistanceWalked() != null) {
                            ((EditText) findViewById(R.id.report_distance))
                                    .setText(String.valueOf(report.getDistanceWalked()));
                        }
                    }

                    @Override
                    public void onFailure(Call<ServiceReportResponse> call, Throwable t) {
                        Log.e(TAG, "Request failed", t);
                    }
                });
    }

    private void saveReport() {
        String start = normalizeTime(text(R.id.report_start));
        String end = normalizeTime(text(R.id.report_end));
        String description = text(R.id.report_description);
        String distanceText = text(R.id.report_distance);
        String incident = text(R.id.report_incident);
        String behavior = text(R.id.report_behavior);
        boolean fed = ((CheckBox) findViewById(R.id.report_fed)).isChecked();

        if (existingReportId == null && (start == null || end == null)) {
            Toast.makeText(this, "Reikia nurodyti laikus.", Toast.LENGTH_SHORT).show();
            return;
        }

        Double distance = null;
        if (!distanceText.isEmpty()) {
            try {
                distance = Double.parseDouble(distanceText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Netinkamas atstumas.", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        ServiceReportRequest request = new ServiceReportRequest(
                reservationId,
                start,
                end,
                description.isEmpty() ? null : description,
                distance,
                fed,
                incident.isEmpty() ? null : incident,
                behavior.isEmpty() ? null : behavior);

        Call<ResponseBody> call = existingReportId == null
                ? ApiClient.getApiService().createReport(request)
                : ApiClient.getApiService().updateReport(existingReportId, request);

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
                    Log.e(TAG, "HTTP " + response.code() + " saving report");
                    Toast.makeText(ServiceReportActivity.this,
                            "Nepavyko išsaugoti.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(ServiceReportActivity.this, "Išsaugota.",
                        Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(ServiceReportActivity.this,
                            "Nepavyko išsaugoti.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private String text(int viewId) {
        return ((EditText) findViewById(viewId)).getText().toString().trim();
    }

    /** "2026-12-06 21:05" or "2026-12-06T21:05" -> "2026-12-06T21:05:00", or null if invalid. */
    private String normalizeTime(String raw) {
        if (raw.isEmpty()) {
            return null;
        }
        String value = raw.replace(' ', 'T');
        if (value.length() == 16) {
            value = value + ":00";
        }
        if (!value.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")) {
            return null;
        }
        return value;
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
