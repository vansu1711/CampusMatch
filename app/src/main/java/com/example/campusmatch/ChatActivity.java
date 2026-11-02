package com.example.campusmatch;

import android.os.Bundle;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusmatch.adapters.ChatMessageAdapter;
import com.example.campusmatch.data.MockDataProvider;
import com.example.campusmatch.data.RealtimeDbHelper;
import com.example.campusmatch.models.ChatMessage;
import com.example.campusmatch.models.UserProfile;
import com.google.android.material.imageview.ShapeableImageView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity implements RealtimeDbHelper.RealtimeMessageCallback {

    public static final String EXTRA_PARTNER_PROFILE = "extra_partner_profile";
    public static final String EXTRA_INITIAL_MESSAGE = "extra_initial_message";

    private ImageView btnChatBack, btnChatInfo, btnGallery, btnCamera, btnSendMessage;
    private ShapeableImageView ivChatAvatar;
    private TextView tvChatPartnerName;
    private RecyclerView rvChatMessages;
    private EditText etMessageInput;

    private ChatMessageAdapter chatAdapter;
    private UserProfile partnerProfile;
    private RealtimeDbHelper realtimeDbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        btnChatBack = findViewById(R.id.btnChatBack);
        btnChatInfo = findViewById(R.id.btnChatInfo);
        ivChatAvatar = findViewById(R.id.ivChatAvatar);
        tvChatPartnerName = findViewById(R.id.tvChatPartnerName);
        rvChatMessages = findViewById(R.id.rvChatMessages);
        etMessageInput = findViewById(R.id.etMessageInput);
        btnGallery = findViewById(R.id.btnGallery);
        btnCamera = findViewById(R.id.btnCamera);
        btnSendMessage = findViewById(R.id.btnSendMessage);

        realtimeDbHelper = RealtimeDbHelper.getInstance(this);

        btnChatBack.setOnClickListener(v -> finish());
        if (btnChatInfo != null) {
            btnChatInfo.setOnClickListener(v -> showChatSafetyOptions());
        }

        // Get passed Profile
        if (getIntent().hasExtra(EXTRA_PARTNER_PROFILE)) {
            partnerProfile = (UserProfile) getIntent().getSerializableExtra(EXTRA_PARTNER_PROFILE);
        }

        if (partnerProfile == null) {
            partnerProfile = MockDataProvider.getSampleProfiles().get(0);
        }

        tvChatPartnerName.setText(partnerProfile.getFormattedNameAge());
        ivChatAvatar.setImageResource(partnerProfile.getAvatarDrawableRes());

        // Load chat history from Real-Time Database!
        List<ChatMessage> chatMessages = realtimeDbHelper.getRealtimeHistory(partnerProfile.getName());
        chatAdapter = new ChatMessageAdapter(chatMessages, partnerProfile.getAvatarDrawableRes());

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvChatMessages.setLayoutManager(layoutManager);
        rvChatMessages.setAdapter(chatAdapter);

        // Register Real-Time Message Listener
        realtimeDbHelper.registerMessageListener(partnerProfile.getName(), this);

        // Check if there is an initial message passed (e.g. icebreaker suggestion)
        if (getIntent().hasExtra(EXTRA_INITIAL_MESSAGE)) {
            String initialMessage = getIntent().getStringExtra(EXTRA_INITIAL_MESSAGE);
            if (!TextUtils.isEmpty(initialMessage)) {
                etMessageInput.setText(initialMessage);
            }
        }

        // Messenger dynamic Like / Send icon toggle
        updateSendButtonState();
        etMessageInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateSendButtonState();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnSendMessage.setOnClickListener(v -> sendMessage());
    }

    @Override
    public void onNewMessage(ChatMessage message) {
        // Real-Time Callback fired when a new message arrives!
        if (chatAdapter != null) {
            chatAdapter.addMessage(message);
            rvChatMessages.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
        }
    }

    private void showChatSafetyOptions() {
        String[] options = {"🚩 Báo cáo tin nhắn / tài khoản", "🚫 Chặn " + partnerProfile.getName()};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("⚙️ Tùy chọn an toàn")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Toast.makeText(this, "Đã gửi báo cáo tin nhắn vi phạm!", Toast.LENGTH_SHORT).show();
                    } else if (which == 1) {
                        com.example.campusmatch.data.BlockManager.blockUser(this, partnerProfile.getName());
                        Toast.makeText(this, "Đã chặn người dùng " + partnerProfile.getName(), Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .show();
    }

    private void updateSendButtonState() {
        String text = etMessageInput.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            btnSendMessage.setImageResource(R.drawable.ic_like_thumb);
        } else {
            btnSendMessage.setImageResource(R.drawable.ic_send_messenger);
        }
    }

    private void sendMessage() {
        String text = etMessageInput.getText().toString().trim();
        String currentTime = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());

        if (TextUtils.isEmpty(text)) {
            text = "👍";
        }

        ChatMessage message = new ChatMessage("msg_rt_" + System.currentTimeMillis(), "me", text, currentTime, true);
        
        // Send via Real-Time Database Manager
        realtimeDbHelper.sendMessageRealtime(partnerProfile.getName(), message);

        etMessageInput.setText("");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (realtimeDbHelper != null && partnerProfile != null) {
            realtimeDbHelper.unregisterMessageListener(partnerProfile.getName(), this);
        }
    }
}
