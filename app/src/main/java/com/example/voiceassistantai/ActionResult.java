package com.example.voiceassistantai;

import android.content.Intent;

public class ActionResult {
    private final boolean success;
    private final String message;
    private final Intent intent;

    public ActionResult(boolean success, String message, Intent intent) {
        this.success = success;
        this.message = message;
        this.intent = intent;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Intent getIntent() {
        return intent;
    }
}
