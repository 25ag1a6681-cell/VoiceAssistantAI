package com.example.voiceassistantai;

import android.accessibilityservice.AccessibilityService;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

public class AiraAccessibilityService extends AccessibilityService {

    public static AiraAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (instance == this) {
            instance = null;
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getPackageName() != null && event.getPackageName().toString().contains("whatsapp")) {
            AccessibilityNodeInfo rootNode = getRootInActiveWindow();
            if (rootNode != null) {
                findAndClickSendButton(rootNode);
                rootNode.recycle();
            }
        }
    }

    public boolean performHome() {
        return performGlobalAction(GLOBAL_ACTION_HOME);
    }

    public boolean performBack() {
        return performGlobalAction(GLOBAL_ACTION_BACK);
    }

    public boolean performRecents() {
        return performGlobalAction(GLOBAL_ACTION_RECENTS);
    }

    public void clearRecentApps() {
        performGlobalAction(GLOBAL_ACTION_RECENTS);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                AccessibilityNodeInfo root = getRootInActiveWindow();
                if (root != null) {
                    findAndClickClearAll(root);
                    root.recycle();
                }
            }
        }, 600);
    }

    private void findAndClickClearAll(AccessibilityNodeInfo node) {
        if (node == null) return;
        CharSequence text = node.getText();
        CharSequence desc = node.getContentDescription();
        String textStr = text != null ? text.toString().toLowerCase() : "";
        String descStr = desc != null ? desc.toString().toLowerCase() : "";

        if (textStr.contains("clear") || textStr.contains("close all") || textStr.contains("clear all") ||
            descStr.contains("clear") || descStr.contains("close all") || descStr.contains("clear all")) {
            if (node.isClickable()) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return;
            } else {
                AccessibilityNodeInfo parent = node.getParent();
                while (parent != null) {
                    if (parent.isClickable()) {
                        parent.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                        parent.recycle();
                        return;
                    }
                    AccessibilityNodeInfo oldParent = parent;
                    parent = parent.getParent();
                    oldParent.recycle();
                }
            }
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                findAndClickClearAll(child);
                child.recycle();
            }
        }
    }

    private void findAndClickSendButton(AccessibilityNodeInfo node) {
        if (node == null) return;

        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                CharSequence text = child.getText();
                CharSequence desc = child.getContentDescription();

                if ((desc != null && desc.toString().toLowerCase().contains("send")) ||
                    (text != null && text.toString().toLowerCase().contains("send"))) {
                    if (child.isClickable()) {
                        child.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                        child.recycle();
                        break;
                    }
                }
                findAndClickSendButton(child);
                child.recycle();
            }
        }
    }

    @Override
    public void onInterrupt() {}
}
