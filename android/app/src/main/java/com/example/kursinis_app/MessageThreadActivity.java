package com.example.kursinis_app;

import android.content.Intent;
import android.os.Bundle;
import android.graphics.Typeface;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kursinis_app.api.ApiClient;
import com.example.kursinis_app.model.MessageRequest;
import com.example.kursinis_app.model.MessageResponse;
import com.example.kursinis_app.model.UserResponse;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MessageThreadActivity extends AppCompatActivity {

    private static final String TAG = "AUTH_ERROR";

    public static final String EXTRA_RESERVATION_ID = "reservation_id";
    public static final String EXTRA_RECEIVER_ID = "receiver_id";

    private int reservationId;
    private int receiverId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionController.isLoggedIn()) {
            goToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_message_thread);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.message_thread_screen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        reservationId = getIntent().getIntExtra(EXTRA_RESERVATION_ID, -1);
        receiverId = getIntent().getIntExtra(EXTRA_RECEIVER_ID, 0);
        if (reservationId == -1) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.thread_title))
                .setText("Rezervacijos #" + reservationId + " žinutės");

        if (receiverId == 0) {
            findViewById(R.id.send_row).setVisibility(Button.GONE);
        } else {
            Button send = findViewById(R.id.send_button);
            send.setOnClickListener(v -> sendMessage());
        }

        loadMessages();
    }

    private void loadMessages() {
        TextView status = findViewById(R.id.thread_status);
        LinearLayout list = findViewById(R.id.thread_list);
        status.setText("Kraunama…");

        ApiClient.getApiService().getReservationMessages(reservationId)
                .enqueue(new Callback<List<MessageResponse>>() {
                    @Override
                    public void onResponse(Call<List<MessageResponse>> call,
                                           Response<List<MessageResponse>> response) {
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
                        status.setText(null);
                        list.removeAllViews();

                        if (messages == null || messages.isEmpty()) {
                            status.setText("Nėra duomenų.");
                            return;
                        }

                        UserResponse me = SessionController.getUser();
                        int myId = me != null ? me.getId() : -1;

                        for (MessageResponse message : messages) {
                            boolean incoming = message.getSender() != null
                                    && message.getSender().getId() != myId;
                            boolean unread = incoming && message.getReadAt() == null;

                            String text = senderName(message) + " · "
                                    + shortDate(message.getSentAt())
                                    + "\n" + message.getContent();
                            if (message.getReadAt() == null && !incoming) {
                                text += "\n(neperžiūrėta)";
                            }

                            TextView item = new TextView(MessageThreadActivity.this);
                            item.setText(text);
                            item.setTextSize(16);
                            item.setPadding(0, 12, 0, 12);
                            if (unread) {
                                item.setTypeface(item.getTypeface(), Typeface.BOLD);
                            }
                            if (incoming && unread) {
                                item.setClickable(true);
                                item.setOnClickListener(v -> markRead(message));
                            }
                            list.addView(item);

                            if (unread) {
                                markRead(message);
                            }
                        }

                        ScrollView scroll = findViewById(R.id.thread_scroll);
                        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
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

    private String senderName(MessageResponse message) {
        UserResponse sender = message.getSender();
        return sender != null ? sender.getUsername() : "";
    }

    private void markRead(MessageResponse message) {
        ApiClient.getApiService().markMessageRead(message.getId())
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        // The thread refreshes on the next load; nothing to do here.
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Log.e(TAG, "Request failed marking read", t);
                    }
                });
    }

    private void sendMessage() {
        EditText input = findViewById(R.id.message_input);
        String content = input.getText().toString().trim();
        if (content.isEmpty()) {
            return;
        }

        ApiClient.getApiService()
                .sendMessage(new MessageRequest(reservationId, receiverId, content))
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
                            Log.e(TAG, "HTTP " + response.code() + " sending message");
                            Toast.makeText(MessageThreadActivity.this,
                                    "Nepavyko išsiųsti.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        input.setText(null);
                        loadMessages();
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Log.e(TAG, "Request failed", t);
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(MessageThreadActivity.this,
                                    "Nepavyko išsiųsti.", Toast.LENGTH_SHORT).show();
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
