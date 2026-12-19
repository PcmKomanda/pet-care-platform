package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.model.ReviewRequest;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WriteReviewActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";
    private static final String[] RATINGS = {"1", "2", "3", "4", "5"};

    public static final String EXTRA_RESERVATION_ID = "reservation_id";
    public static final String EXTRA_TARGET_USER_ID = "target_user_id";
    public static final String EXTRA_TARGET_COMPANY_ID = "target_company_id";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_REVIEW_ID = "review_id";
    public static final String EXTRA_EXISTING_RATING = "existing_rating";
    public static final String EXTRA_EXISTING_COMMENT = "existing_comment";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_write_review);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.write_review_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        ((TextView) findViewById(R.id.review_title))
                .setText(title == null ? "Įvertinimas" : title);

        Spinner rating = findViewById(R.id.review_rating);
        rating.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, RATINGS));

        if (getIntent().hasExtra(EXTRA_REVIEW_ID)) {
            int existingRating = getIntent().getIntExtra(EXTRA_EXISTING_RATING, 0);
            for (int i = 0; i < RATINGS.length; i++) {
                if (Integer.parseInt(RATINGS[i]) == existingRating) {
                    rating.setSelection(i);
                    break;
                }
            }
            String existingComment = getIntent().getStringExtra(EXTRA_EXISTING_COMMENT);
            if (existingComment != null) {
                ((EditText) findViewById(R.id.review_comment)).setText(existingComment);
            }
        }

        Button submit = findViewById(R.id.submit_review_button);
        submit.setOnClickListener(v -> submitReview());
    }

    private void submitReview() {
        int reservationId = getIntent().getIntExtra(EXTRA_RESERVATION_ID, -1);
        int targetUserId = getIntent().getIntExtra(EXTRA_TARGET_USER_ID, 0);
        int targetCompanyId = getIntent().getIntExtra(EXTRA_TARGET_COMPANY_ID, 0);
        String ratingText = (String) ((Spinner) findViewById(R.id.review_rating)).getSelectedItem();
        String comment = ((EditText) findViewById(R.id.review_comment))
                .getText().toString().trim();

        if (ratingText == null) {
            return;
        }

        ReviewRequest request = new ReviewRequest(reservationId,
                targetUserId > 0 ? targetUserId : null,
                targetCompanyId > 0 ? targetCompanyId : null,
                Integer.parseInt(ratingText),
                comment.isEmpty() ? null : comment);

        boolean editing = getIntent().hasExtra(EXTRA_REVIEW_ID);
        Call<ResponseBody> call = editing
                ? ApiClient.getApiService().updateReview(
                        getIntent().getIntExtra(EXTRA_REVIEW_ID, 0), request)
                : ApiClient.getApiService().createReview(request);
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
                    Log.e(TAG, "HTTP " + response.code() + " creating review");
                    Toast.makeText(WriteReviewActivity.this,
                            "Nepavyko pateikti atsiliepimo.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(WriteReviewActivity.this,
                        "Atsiliepimas pateiktas.", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(WriteReviewActivity.this,
                            "Nepavyko pateikti atsiliepimo.", Toast.LENGTH_SHORT).show();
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
