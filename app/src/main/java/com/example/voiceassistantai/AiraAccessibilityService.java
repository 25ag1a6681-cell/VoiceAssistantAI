package com.example.voiceassistantai;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

public class AiraAccessibilityService extends AccessibilityService {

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
