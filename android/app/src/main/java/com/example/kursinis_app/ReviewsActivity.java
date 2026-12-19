package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.model.CompanySummary;
import com.example.kursinis_app.model.ReviewResponse;
import com.example.kursinis_app.model.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReviewsActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_reviews);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reviews_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (SessionController.isLoggedIn()) {
            loadReviews();
        }
    }

    private void loadReviews() {
        TextView status = findViewById(R.id.reviews_status);
        LinearLayout list = findViewById(R.id.reviews_list);
        status.setText("Kraunama…");
        list.removeAllViews();

        ApiClient.getApiService().getMyReviews().enqueue(new Callback<List<ReviewResponse>>() {
            @Override
            public void onResponse(Call<List<ReviewResponse>> call, Response<List<ReviewResponse>> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (!response.isSuccessful()) {
                    if (response.code() == 401) {
                        SessionController.end();
                        goToLogin();
                        return;
                    }
                    Log.e(TAG, "HTTP " + response.code() + " loading reviews");
                    status.setText("Nepavyko užkrauti duomenų.");
                    return;
                }

                List<ReviewResponse> reviews = response.body();
                if (reviews == null || reviews.isEmpty()) {
                    status.setText("Nėra duomenų.");
                    return;
                }

                status.setText(null);
                for (ReviewResponse review : reviews) {
                    list.addView(item(review));
                }
            }

            @Override
            public void onFailure(Call<List<ReviewResponse>> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    status.setText("Nepavyko užkrauti duomenų.");
                }
            }
        });
    }

    private View item(ReviewResponse review) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);

        CompanySummary company = review.getReviewedCompany();
        String companyName = company != null ? company.getName() : "";
        String text = review.getRating() + "★ " + companyName
                + " (rezervacija #" + review.getReservationId() + ")"
                + "\n" + review.getComment();

        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(16);
        view.setPadding(0, 12, 0, 12);
        row.addView(view);

        row.setOnClickListener(v -> {
            Intent intent = new Intent(this, WriteReviewActivity.class);
            intent.putExtra(WriteReviewActivity.EXTRA_REVIEW_ID, review.getId());
            intent.putExtra(WriteReviewActivity.EXTRA_RESERVATION_ID, review.getReservationId());
            UserResponse reviewedUser = review.getReviewedUser();
            if (reviewedUser != null) {
                intent.putExtra(WriteReviewActivity.EXTRA_TARGET_USER_ID, reviewedUser.getId());
            }
            if (company != null) {
                intent.putExtra(WriteReviewActivity.EXTRA_TARGET_COMPANY_ID, company.getId());
            }
            intent.putExtra(WriteReviewActivity.EXTRA_EXISTING_RATING, review.getRating());
            intent.putExtra(WriteReviewActivity.EXTRA_EXISTING_COMMENT, review.getComment());
            intent.putExtra(WriteReviewActivity.EXTRA_TITLE, "Redaguoti atsiliepimą");
            startActivity(intent);
        });

        return row;
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
