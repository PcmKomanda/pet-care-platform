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
import com.example.kursinis_app.model.MessageResponse;
import com.example.kursinis_app.model.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MessagesActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_messages);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.messages_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        loadMessages();
    }

    private void loadMessages() {
        TextView status = findViewById(R.id.messages_status);
        LinearLayout list = findViewById(R.id.messages_list);
        status.setText("Kraunama…");

        ApiClient.getApiService().getMyMessages().enqueue(new Callback<List<MessageResponse>>() {
            @Override
            public void onResponse(Call<List<MessageResponse>> call, Response<List<MessageResponse>> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (!response.isSuccessful()) {
                    if (response.code() == 401) {
                        SessionController.end();
                        goToLogin();
                        return;
                    }
                    Log.e(TAG, "HTTP " + response.code() + " loading messages");
                    status.setText("Nepavyko užkrauti duomenų.");
                    return;
                }

                List<MessageResponse> messages = response.body();
                if (messages == null || messages.isEmpty()) {
                    status.setText("Nėra duomenų.");
                    return;
                }

                status.setText(null);
                UserResponse me = SessionController.getUser();
                int myId = me != null ? me.getId() : -1;

                for (MessageResponse message : messages) {
                    TextView itemView = item(messageText(message));
                    itemView.setClickable(true);
                    int reservationId = message.getReservationId();
                    int otherPartyId = otherPartyId(message, myId);
                    itemView.setOnClickListener(v -> {
                        Intent intent = new Intent(MessagesActivity.this,
                                MessageThreadActivity.class);
                        intent.putExtra(MessageThreadActivity.EXTRA_RESERVATION_ID, reservationId);
                        intent.putExtra(MessageThreadActivity.EXTRA_RECEIVER_ID, otherPartyId);
                        startActivity(intent);
                    });
                    list.addView(itemView);
                }
            }

            @Override
            public void onFailure(Call<List<MessageResponse>> call, Throwable t) {
                Log.e(TAG, "Request failed", t);
                if (!isFinishing() && !isDestroyed()) {
                    status.setText("Nepavyko užkrauti duomenų.");
                }
            }
        });
    }

    private int otherPartyId(MessageResponse message, int myId) {
        UserResponse sender = message.getSender();
        UserResponse receiver = message.getReceiver();

        boolean sentByMe = sender != null && sender.getId() == myId;
        if (sentByMe) {
            return receiver != null ? receiver.getId() : 0;
        }
        return sender != null ? sender.getId() : 0;
    }

    private String messageText(MessageResponse message) {
        UserResponse sender = message.getSender();
        UserResponse receiver = message.getReceiver();
        String senderName = sender != null ? sender.getUsername() : "";
        String receiverName = receiver != null ? receiver.getUsername() : "";

        return senderName + " → " + receiverName
                + " (rezervacija #" + message.getReservationId() + ", "
                + shortDate(message.getSentAt()) + ")"
                + "\n" + message.getContent();
    }

    private String shortDate(String iso) {
        if (iso == null || iso.length() < 16) {
            return iso == null ? "" : iso;
        }
        return iso.substring(0, 16).replace('T', ' ');
    }

    private TextView item(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(16);
        view.setPadding(0, 12, 0, 12);
        return view;
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
