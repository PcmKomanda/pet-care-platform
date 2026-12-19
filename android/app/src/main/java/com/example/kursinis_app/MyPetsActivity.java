package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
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

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyPetsActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_my_pets);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.my_pets_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        Button addPet = findViewById(R.id.add_pet_button);
        addPet.setOnClickListener(v ->
                startActivity(new Intent(this, PetFormActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (SessionController.isLoggedIn()) {
            loadPets();
        }
    }

    private void loadPets() {
        TextView status = findViewById(R.id.pets_status);
        LinearLayout list = findViewById(R.id.pets_list);
        status.setText("Kraunama…");
        list.removeAllViews();

        ApiClient.getApiService().getMyPets().enqueue(new Callback<List<PetResponse>>() {
            @Override
            public void onResponse(Call<List<PetResponse>> call, Response<List<PetResponse>> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (!response.isSuccessful()) {
                    if (response.code() == 401) {
                        SessionController.end();
                        goToLogin();
                        return;
                    }
                    Log.e(TAG, "HTTP " + response.code() + " loading pets");
                    status.setText("Nepavyko užkrauti duomenų.");
                    return;
                }

                List<PetResponse> pets = response.body();
                if (pets == null || pets.isEmpty()) {
                    status.setText("Nėra duomenų.");
                    return;
                }

                status.setText(null);
                for (PetResponse pet : pets) {
                    list.addView(item(pet));
                }
            }

            @Override
            public void onFailure(Call<List<PetResponse>> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    status.setText("Nepavyko užkrauti duomenų.");
                }
            }
        });
    }

    private View item(PetResponse pet) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);

        String text = pet.getName() + " (" + pet.getSpecies() + "), veislė: "
                + pet.getBreed() + ", " + pet.getAge() + " m., "
                + pet.getWeight() + " kg";
        if (pet.getDescription() != null && !pet.getDescription().isEmpty()) {
            text += "\n" + pet.getDescription();
        }

        TextView info = new TextView(this);
        info.setText(text);
        info.setTextSize(16);
        info.setGravity(Gravity.TOP);
        info.setPadding(0, 12, 0, 12);
        row.addView(info);

        row.setOnClickListener(v -> {
            Intent intent = new Intent(this, PetFormActivity.class);
            intent.putExtra(PetFormActivity.EXTRA_PET_ID, pet.getId());
            intent.putExtra(PetFormActivity.EXTRA_PET_NAME, pet.getName());
            intent.putExtra(PetFormActivity.EXTRA_PET_SPECIES, pet.getSpecies());
            intent.putExtra(PetFormActivity.EXTRA_PET_BREED, pet.getBreed());
            intent.putExtra(PetFormActivity.EXTRA_PET_BIRTH_DATE, pet.getBirthDate());
            intent.putExtra(PetFormActivity.EXTRA_PET_WEIGHT, String.valueOf(pet.getWeight()));
            intent.putExtra(PetFormActivity.EXTRA_PET_DESCRIPTION, pet.getDescription());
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
