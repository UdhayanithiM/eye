package com.example.ambieye;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ambieye.api.ApiService;
import com.example.ambieye.api.RetrofitClient;
import com.example.ambieye.api.model.QueryMessageRequest;
import com.example.ambieye.api.model.QueryMessageResponse;
import com.example.ambieye.api.model.QueryResponse;

// --- ADDED IMPORTS ---
import com.example.ambieye.db.AppDatabase;
import com.example.ambieye.db.UserEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
// --- END IMPORTS ---

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QueryChatActivity extends AppCompatActivity {

    private static final String TAG = "QueryChatActivity";

    private RecyclerView chatRecyclerView;
    private QueryMessageAdapter adapter;
    private List<QueryMessageResponse> messageList = new ArrayList<>();

    private EditText etMessage;
    private ImageButton btnSend;

    private ApiService apiService;
    private String authToken;
    private int queryId;
    private int localUserId; // The local ID of the person using the app

    // --- ADDED DB FIELDS ---
    private AppDatabase db;
    private ExecutorService executor;
    private UserEntity currentUser;
    // --- END ---

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_query_chat);

        // --- Get data from the previous activity ---
        queryId = getIntent().getIntExtra("QUERY_ID", -1);
        localUserId = getIntent().getIntExtra("LOCAL_USER_ID", -1); // This is the local DB ID

        if (queryId == -1 || localUserId == -1) {
            Toast.makeText(this, "Error: Invalid Query or User ID.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        apiService = RetrofitClient.getApiService();
        authToken = getAuthToken();
        // --- INITIALIZE DB ---
        db = AppDatabase.getDatabase(getApplicationContext());
        executor = Executors.newSingleThreadExecutor();
        // --- END ---

        if (authToken == null) {
            Toast.makeText(this, "Error: Not logged in.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // --- Setup Toolbar ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // --- Find Views ---
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        // --- Set Click Listeners ---
        btnSend.setOnClickListener(v -> sendMessage());

        // --- Setup RecyclerView ---
        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // So messages start from the bottom
        chatRecyclerView.setLayoutManager(layoutManager);

        // --- LOAD USER FIRST, THEN LOAD CHAT ---
        loadCurrentUser();
    }

    // --- NEW METHOD ---
    // We load the user from the local DB to find their SERVER ID
    private void loadCurrentUser() {
        executor.execute(() -> {
            currentUser = db.userDao().findById(localUserId);

            runOnUiThread(() -> {
                if (currentUser == null || currentUser.serverId == null) {
                    Toast.makeText(this, "Error: Could not find user's server ID.", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }

                // --- THIS IS THE FIX ---
                // Now we create the adapter using the correct SERVER ID
                adapter = new QueryMessageAdapter(messageList, currentUser.serverId);
                chatRecyclerView.setAdapter(adapter);
                // --- END OF FIX ---

                // Now that adapter is ready, load the chat history
                loadQueryDetails();
            });
        });
    }


    private void loadQueryDetails() {
        // We can only run this AFTER the adapter is created
        if (adapter == null) {
            return;
        }

        apiService.getQueryDetails(authToken, queryId).enqueue(new Callback<QueryResponse>() {
            @Override
            public void onResponse(@NonNull Call<QueryResponse> call, @NonNull Response<QueryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    QueryResponse query = response.body();

                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle(query.getSubject());
                    }

                    messageList.clear();
                    messageList.addAll(query.getMessages());
                    adapter.notifyDataSetChanged();
                    chatRecyclerView.scrollToPosition(messageList.size() - 1);
                } else {
                    Log.e(TAG, "Failed to load query details: " + response.message());
                    Toast.makeText(QueryChatActivity.this, "Failed to load messages.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<QueryResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "Network error loading query details: " + t.getMessage());
                Toast.makeText(QueryChatActivity.this, "Network error.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendMessage() {
        String messageText = etMessage.getText().toString().trim();
        if (messageText.isEmpty()) {
            return;
        }
        btnSend.setEnabled(false);
        QueryMessageRequest request = new QueryMessageRequest(messageText);

        apiService.postMessage(authToken, queryId, request).enqueue(new Callback<QueryMessageResponse>() {
            @Override
            public void onResponse(@NonNull Call<QueryMessageResponse> call, @NonNull Response<QueryMessageResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    QueryMessageResponse newMessage = response.body();
                    messageList.add(newMessage);
                    adapter.notifyItemInserted(messageList.size() - 1);
                    chatRecyclerView.scrollToPosition(messageList.size() - 1);
                    etMessage.setText("");
                } else {
                    Log.e(TAG, "Failed to send message: " + response.message());
                    Toast.makeText(QueryChatActivity.this, "Message failed to send.", Toast.LENGTH_SHORT).show();
                }
                btnSend.setEnabled(true);
            }

            @Override
            public void onFailure(@NonNull Call<QueryMessageResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "Network error sending message: " + t.getMessage());
                Toast.makeText(QueryChatActivity.this, "Network error.", Toast.LENGTH_SHORT).show();
                btnSend.setEnabled(true);
            }
        });
    }

    private String getAuthToken() {
        SharedPreferences prefs = getSharedPreferences("EyeNovaPrefs", MODE_PRIVATE);
        return prefs.getString("AUTH_TOKEN", null);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}