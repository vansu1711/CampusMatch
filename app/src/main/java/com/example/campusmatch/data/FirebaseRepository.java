package com.example.campusmatch.data;

import android.content.Context;

import com.example.campusmatch.models.UserProfile;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FirebaseRepository {

    public interface AuthCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    public interface ProfileCallback {
        void onSuccess(UserProfile profile);
        void onError(String error);
    }

    private static FirebaseRepository instance;
    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;

    private FirebaseRepository() {
        mAuth = FirebaseAuth.getInstance();
        try {
            mFirestore = FirebaseFirestore.getInstance();
        } catch (Exception ignored) {}
    }

    public static synchronized FirebaseRepository getInstance() {
        if (instance == null) {
            instance = new FirebaseRepository();
        }
        return instance;
    }

    private String formatEmail(String inputUsernameOrEmail) {
        if (inputUsernameOrEmail == null) return "";
        if (inputUsernameOrEmail.contains("@")) {
            return inputUsernameOrEmail.trim();
        }
        return inputUsernameOrEmail.trim().toLowerCase() + "@campusmatch.edu.vn";
    }

    // 1. Firebase Auth Registration Online
    public void registerUserOnline(String usernameOrEmail, String password, AuthCallback callback) {
        String email = formatEmail(usernameOrEmail);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null && callback != null) {
                            callback.onSuccess("Đăng ký tài khoản Firebase Cloud thành công!");
                        }
                    } else {
                        if (callback != null) {
                            String err = task.getException() != null ? task.getException().getLocalizedMessage() : "Lỗi đăng ký Firebase";
                            callback.onError(err);
                        }
                    }
                });
    }

    // 2. Firebase Auth Login Online
    public void loginUserOnline(String usernameOrEmail, String password, AuthCallback callback) {
        String email = formatEmail(usernameOrEmail);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (callback != null) {
                            callback.onSuccess("Đăng nhập Firebase Cloud thành công!");
                        }
                    } else {
                        if (callback != null) {
                            String err = task.getException() != null ? task.getException().getLocalizedMessage() : "Lỗi đăng nhập Firebase";
                            callback.onError(err);
                        }
                    }
                });
    }

    // 3. Save User Profile Online to Cloud Firestore
    public void saveProfileOnline(UserProfile profile, AuthCallback callback) {
        if (mFirestore == null || profile == null) return;

        FirebaseUser currentUser = mAuth.getCurrentUser();
        String uid = currentUser != null ? currentUser.getUid() : profile.getId();

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", profile.getName());
        userMap.put("age", profile.getAge());
        userMap.put("location", profile.getLocation());
        userMap.put("school", profile.getSchool());
        userMap.put("major", profile.getMajor());
        userMap.put("bio", profile.getBio());
        userMap.put("interests", profile.getInterests());
        userMap.put("customAvatarUri", profile.getCustomAvatarUri());
        userMap.put("customPhotos", profile.getCustomPhotoUriList());

        mFirestore.collection("users")
                .document(uid)
                .set(userMap)
                .addOnSuccessListener(aVoid -> {
                    if (callback != null) callback.onSuccess("Đã đồng bộ hồ sơ lên Firebase Cloud!");
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e.getLocalizedMessage());
                });
    }

    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }
}
