package com.example.voiceassistantai;

public class NormalizationUtils {
    public static String normalizeCommand(String rawCommand) {
        if (rawCommand == null) return "";
        String cmd = rawCommand.toLowerCase().trim();

        // Pronunciation corrections, regional Indian accents, Tanglish, and slang
        cmd = cmd.replace("what's up", "whatsapp")
                .replace("whtsup", "whatsapp")
                .replace("whats up", "whatsapp")
                .replace("whatspp", "whatsapp")
                .replace("you tube", "youtube")
                .replace("youtub", "youtube")
                .replace("instagaram", "instagram")
                .replace("insta", "instagram")
                .replace("gpay", "google pay")
                .replace("chey", "open")
                .replace("pampinchu", "send")
                .replace("chupinchu", "open")
                .replace("penchu", "increase")
                .replace("pangu", "share")
                .replace("sollu", "say");

        return cmd;
    }
}
