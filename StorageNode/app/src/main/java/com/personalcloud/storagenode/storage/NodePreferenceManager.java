package com.personalcloud.storagenode.storage;

import android.content.Context;
import android.content.SharedPreferences;

public class NodePreferenceManager {

    private static final String PREF_NAME = "node_preferences";

    private static final String KEY_NODE_ID = "node_id";
    private static final String KEY_SHARED_SECRET = "shared_secret";

    private final SharedPreferences preferences;

    public NodePreferenceManager(Context context) {
        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    public void saveNodeCredentials(
            String nodeId,
            String sharedSecret) {

        preferences.edit()
                .putString(KEY_NODE_ID, nodeId)
                .putString(KEY_SHARED_SECRET, sharedSecret)
                .apply();
    }

    public String getNodeId() {
        return preferences.getString(KEY_NODE_ID, null);
    }

    public String getSharedSecret() {
        return preferences.getString(KEY_SHARED_SECRET, null);
    }

    public boolean isRegistered() {
        return getNodeId() != null
                && getSharedSecret() != null;
    }

    public void clear() {
        preferences.edit().clear().apply();
    }
}