package com.example.universeai;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    ApiService api;
    ChatAdapter adapter;
    List<MessageModel> messages;
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // UI references
        RecyclerView chatRecycler = findViewById(R.id.chatRecyclerView);
        EditText input = findViewById(R.id.inputText);
        Button sendBtn = findViewById(R.id.sendBtn);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        // Setup chat
        messages = new ArrayList<>();
        adapter = new ChatAdapter(messages);
        chatRecycler.setAdapter(adapter);
        chatRecycler.setLayoutManager(new LinearLayoutManager(this));
        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        // Setup Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.0.8:5000/") // change to your PC IP
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(ApiService.class);

        // Send button action
        sendBtn.setOnClickListener(v -> {
            String msg = input.getText().toString().trim();
            if (!msg.isEmpty()) {
                // Add user message
                messages.add(new MessageModel(msg, true));
                adapter.notifyItemInserted(messages.size() - 1);
                chatRecycler.scrollToPosition(messages.size() - 1);

                input.setText("");

                // Send to server
                sendMessage(msg, chatRecycler);
            }
        });

        // Menu click listener
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_profile) {
                Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.nav_settings) {
                Toast.makeText(this, "Settings clicked", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.nav_about) {
                Toast.makeText(this, "About clicked", Toast.LENGTH_SHORT).show();
            }
            drawerLayout.closeDrawers();
            return true;
        });

    }

    private void sendMessage(String msg, RecyclerView chatRecycler) {
        // Show typing bubble
        MessageModel typingBubble = new MessageModel("Typing...", false, true);
        messages.add(typingBubble);
        adapter.notifyItemInserted(messages.size() - 1);
        chatRecycler.scrollToPosition(messages.size() - 1);

        api.sendMessage(new Message(msg)).enqueue(new Callback<Reply>() {
            @Override
            public void onResponse(Call<Reply> call, Response<Reply> response) {
                // Remove typing bubble
                int index = messages.indexOf(typingBubble);
                if (index >= 0) {
                    messages.remove(index);
                    adapter.notifyItemRemoved(index);
                }

                if (response.isSuccessful() && response.body() != null) {
                    messages.add(new MessageModel(response.body().reply, false));
                } else {
                    messages.add(new MessageModel("Error: " + response.code(), false));
                }
                adapter.notifyItemInserted(messages.size() - 1);
                chatRecycler.scrollToPosition(messages.size() - 1);
            }

            @Override
            public void onFailure(Call<Reply> call, Throwable t) {
                // Remove typing bubble
                int index = messages.indexOf(typingBubble);
                if (index >= 0) {
                    messages.remove(index);
                    adapter.notifyItemRemoved(index);
                }

                messages.add(new MessageModel("Failed: " + t.getMessage(), false));
                adapter.notifyItemInserted(messages.size() - 1);
                chatRecycler.scrollToPosition(messages.size() - 1);
            }

        });
    }

}
