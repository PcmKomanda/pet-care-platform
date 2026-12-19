package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.model.PetRequest;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PetFormActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";
    private static final String[] SPECIES = {"DOG", "CAT", "BIRD", "RABBIT", "FISH", "OTHER"};

    public static final String EXTRA_PET_ID = "pet_id";
    public static final String EXTRA_PET_NAME = "pet_name";
    public static final String EXTRA_PET_SPECIES = "pet_species";
    public static final String EXTRA_PET_BREED = "pet_breed";
    public static final String EXTRA_PET_BIRTH_DATE = "pet_birth_date";
    public static final String EXTRA_PET_WEIGHT = "pet_weight";
    public static final String EXTRA_PET_DESCRIPTION = "pet_description";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_pet_form);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.pet_form_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        Spinner species = findViewById(R.id.pet_species);
        species.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, SPECIES));

        Intent intent = getIntent();
        boolean editing = intent.hasExtra(EXTRA_PET_ID);
        if (editing) {
            ((TextView) findViewById(R.id.pet_form_title)).setText("Redaguoti augintinį");
            fill(R.id.pet_name, intent.getStringExtra(EXTRA_PET_NAME));
            fill(R.id.pet_breed, intent.getStringExtra(EXTRA_PET_BREED));
            fill(R.id.pet_birth_date, intent.getStringExtra(EXTRA_PET_BIRTH_DATE));
            fill(R.id.pet_description, intent.getStringExtra(EXTRA_PET_DESCRIPTION));
            String weight = intent.getStringExtra(EXTRA_PET_WEIGHT);
            if (weight != null) {
                ((EditText) findViewById(R.id.pet_weight)).setText(weight);
            }
            String petSpecies = intent.getStringExtra(EXTRA_PET_SPECIES);
            for (int i = 0; i < SPECIES.length; i++) {
                if (SPECIES[i].equals(petSpecies)) {
                    species.setSelection(i);
                    break;
                }
            }
        }

        Button save = findViewById(R.id.save_pet_button);
        save.setOnClickListener(v -> savePet());

        Button delete = findViewById(R.id.delete_pet_button);
        if (editing) {
            delete.setOnClickListener(v -> confirmDelete());
        } else {
            delete.setVisibility(View.GONE);
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Ištrinti augintinį")
                .setMessage("Ar tikrai norite ištrinti šį augintinį?")
                .setPositiveButton("Ištrinti", (d, which) -> deletePet())
                .setNegativeButton("Atšaukti", null)
                .show();
    }

    private void deletePet() {
        int petId = getIntent().getIntExtra(EXTRA_PET_ID, 0);

        ApiClient.getApiService().deletePet(petId).enqueue(new Callback<ResponseBody>() {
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
                    Log.e(TAG, "HTTP " + response.code() + " deleting pet");
                    Toast.makeText(PetFormActivity.this, "Nepavyko ištrinti.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(PetFormActivity.this, "Ištrinta.", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(PetFormActivity.this, "Nepavyko ištrinti.",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void savePet() {
        String name = text(R.id.pet_name);
        String breed = text(R.id.pet_breed);
        String birthDate = text(R.id.pet_birth_date);
        String weightText = text(R.id.pet_weight);
        String description = text(R.id.pet_description);
        String species = (String) ((Spinner) findViewById(R.id.pet_species)).getSelectedItem();

        if (name.isEmpty() || species == null) {
            Toast.makeText(this, "Trūksta duomenų.", Toast.LENGTH_SHORT).show();
            return;
        }

        double weight;
        try {
            weight = weightText.isEmpty() ? 0 : Double.parseDouble(weightText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Netinkamas svoris.", Toast.LENGTH_SHORT).show();
            return;
        }

        PetRequest request = new PetRequest(name,
                description.isEmpty() ? null : description,
                species,
                breed.isEmpty() ? null : breed,
                birthDate.isEmpty() ? null : birthDate,
                weight);

        Integer petId = getIntent().hasExtra(EXTRA_PET_ID)
                ? getIntent().getIntExtra(EXTRA_PET_ID, 0)
                : null;

        Call<ResponseBody> call = petId != null
                ? ApiClient.getApiService().updatePet(petId, request)
                : ApiClient.getApiService().createPet(request);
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
                    Log.e(TAG, "HTTP " + response.code() + " saving pet");
                    Toast.makeText(PetFormActivity.this, "Nepavyko išsaugoti.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(PetFormActivity.this, "Išsaugota.", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(PetFormActivity.this, "Nepavyko išsaugoti.",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void fill(int viewId, String value) {
        if (value != null) {
            ((EditText) findViewById(viewId)).setText(value);
        }
    }

    private String text(int viewId) {
        return ((EditText) findViewById(viewId)).getText().toString().trim();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
