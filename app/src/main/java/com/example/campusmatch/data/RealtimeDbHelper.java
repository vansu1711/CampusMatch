package com.example.campusmatch.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.campusmatch.models.ChatMessage;
import com.example.campusmatch.models.UserProfile;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Real-Time Database Manager
 * Quản lý đồng bộ dữ liệu nhắn tin, tài khoản và Match ở thời gian thực (Real-time Sync).
 */
public class RealtimeDbHelper {

    public interface RealtimeMessageCallback {
        void onNewMessage(ChatMessage message);
    }

    public interface RealtimeAuthCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    private static RealtimeDbHelper instance;
    private CampusMatchDbHelper dbHelper;

    private Map<String, List<RealtimeMessageCallback>> messageListeners = new HashMap<>();
    private Handler realtimeHandler = new Handler(Looper.getMainLooper());

    private RealtimeDbHelper(Context context) {
        dbHelper = new CampusMatchDbHelper(context.getApplicationContext());
    }

    public static synchronized RealtimeDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new RealtimeDbHelper(context);
        }
        return instance;
    }

    // --- REALTIME CHAT MESSAGING ---
    public void sendMessageRealtime(String partnerName, ChatMessage message) {
        // Save to Database
        dbHelper.saveChatMessage(partnerName, message);

        // Notify active real-time listeners immediately
        notifyMessageListeners(partnerName, message);

        // Auto simulated real-time response from partner after 3 seconds
        simulatePartnerRealtimeResponse(partnerName, message.getText());
    }

    public void registerMessageListener(String partnerName, RealtimeMessageCallback callback) {
        if (!messageListeners.containsKey(partnerName)) {
            messageListeners.put(partnerName, new ArrayList<>());
        }
        messageListeners.get(partnerName).add(callback);
    }

    public void unregisterMessageListener(String partnerName, RealtimeMessageCallback callback) {
        if (messageListeners.containsKey(partnerName)) {
            messageListeners.get(partnerName).remove(callback);
        }
    }

    private void notifyMessageListeners(String partnerName, ChatMessage message) {
        if (messageListeners.containsKey(partnerName)) {
            for (RealtimeMessageCallback callback : messageListeners.get(partnerName)) {
                callback.onNewMessage(message);
            }
        }
    }

    private void simulatePartnerRealtimeResponse(String partnerName, String userText) {
        realtimeHandler.postDelayed(() -> {
            String currentTime = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            String responseText = "Cảm ơn bạn! Rất vui được trò chuyện thời gian thực với bạn 😊";

            if (userText.toLowerCase().contains("chào") || userText.toLowerCase().contains("hi")) {
                responseText = "Chào bạn nha! Hôm nay bạn đi học ở trường vui không? 😄";
            } else if (userText.toLowerCase().contains("cafe") || userText.toLowerCase().contains("cà phê")) {
                responseText = "Ý hay đó! Khi nào rảnh tụi mình đi cafe ở khu ĐHQG nha ☕";
            } else if (userText.contains("👍")) {
                responseText = "👍 Thích quá nè!";
            }

            ChatMessage partnerMessage = new ChatMessage("msg_rt_" + System.currentTimeMillis(), partnerName, responseText, currentTime, false);
            dbHelper.saveChatMessage(partnerName, partnerMessage);

            notifyMessageListeners(partnerName, partnerMessage);
        }, 3000);
    }

    // --- REALTIME USER AUTHENTICATION ---
    public void registerUserRealtime(String username, String password, RealtimeAuthCallback callback) {
        boolean success = dbHelper.registerUser(username, password);
        if (success) {
            callback.onSuccess("Đã đăng ký tài khoản thành công ở thời gian thực!");
        } else {
            callback.onError("Tài khoản đã tồn tại hoặc có lỗi xảy ra.");
        }
    }

    public void loginUserRealtime(String username, String password, RealtimeAuthCallback callback) {
        boolean success = dbHelper.checkLogin(username, password);
        if (success) {
            callback.onSuccess("Đăng nhập thành công!");
        } else {
            callback.onError("Sai tên đăng nhập hoặc mật khẩu.");
        }
    }

    public List<ChatMessage> getRealtimeHistory(String partnerName) {
        return dbHelper.getChatHistory(partnerName);
    }
}
