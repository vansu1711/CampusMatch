package com.example.campusmatch.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class BlockManager {

    private static final String PREF_BLOCK_MANAGER = "pref_block_manager_data";
    private static final String KEY_BLOCKED_USERS = "key_blocked_user_ids";

    public static void blockUser(Context context, String userIdOrName) {
        if (context == null || userIdOrName == null) return;

        SharedPreferences prefs = context.getSharedPreferences(PREF_BLOCK_MANAGER, Context.MODE_PRIVATE);
        Set<String> blockedSet = new HashSet<>(prefs.getStringSet(KEY_BLOCKED_USERS, new HashSet<>()));
        blockedSet.add(userIdOrName);

        prefs.edit().putStringSet(KEY_BLOCKED_USERS, blockedSet).apply();
    }

    public static void unblockUser(Context context, String userIdOrName) {
        if (context == null || userIdOrName == null) return;

        SharedPreferences prefs = context.getSharedPreferences(PREF_BLOCK_MANAGER, Context.MODE_PRIVATE);
        Set<String> blockedSet = new HashSet<>(prefs.getStringSet(KEY_BLOCKED_USERS, new HashSet<>()));
        blockedSet.remove(userIdOrName);

        prefs.edit().putStringSet(KEY_BLOCKED_USERS, blockedSet).apply();
    }

    public static boolean isUserBlocked(Context context, String userIdOrName) {
        if (context == null || userIdOrName == null) return false;

        SharedPreferences prefs = context.getSharedPreferences(PREF_BLOCK_MANAGER, Context.MODE_PRIVATE);
        Set<String> blockedSet = prefs.getStringSet(KEY_BLOCKED_USERS, new HashSet<>());
        return blockedSet.contains(userIdOrName);
    }
}
