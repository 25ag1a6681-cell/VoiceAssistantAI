package com.example.voiceassistantai;

public class NormalizationUtils {
    public static String normalizeCommand(String rawCommand) {
        if (rawCommand == null) return "";
        String cmd = rawCommand.toLowerCase().trim();

        if (cmd.equals("what's up") || cmd.equals("whtsup") || cmd.equals("whats up") || cmd.equals("whatspp") || cmd.equals("whatsaap")) {
            return "whatsapp";
        }
        if (cmd.equals("you tube") || cmd.equals("youtub") || cmd.equals("yootube")) {
            return "youtube";
        }
        if (cmd.equals("instagaram") || cmd.equals("insta") || cmd.equals("instgram")) {
            return "instagram";
        }
        if (cmd.equals("gpay") || cmd.equals("g pay")) {
            return "google pay";
        }
        if (cmd.equals("face book") || cmd.equals("fb")) {
            return "facebook";
        }
        if (cmd.equals("tele gram") || cmd.equals("tgram")) {
            return "telegram";
        }

        // Substring / Phrasing replacements & Tanglish / Slang normalization
        cmd = cmd.replace("what's up", "whatsapp")
                .replace("whtsup", "whatsapp")
                .replace("whats up", "whatsapp")
                .replace("whatspp", "whatsapp")
                .replace("whatsaap", "whatsapp")
                .replace("you tube", "youtube")
                .replace("youtub", "youtube")
                .replace("yootube", "youtube")
                .replace("instagaram", "instagram")
                .replace("instgram", "instagram")
                .replace("gpay", "google pay")
                .replace("g pay", "google pay")
                .replace("face book", "facebook")
                .replace("fb", "facebook")
                .replace("tele gram", "telegram")
                .replace("tgram", "telegram")
                .replace("cheya", "open")
                .replace("chey", "open")
                .replace("chupinchu", "open")
                .replace("tira", "open")
                .replace("pampinchu", "send")
                .replace("pampu", "send")
                .replace("anupinchu", "send")
                .replace("penchu", "increase")
                .replace("koottu", "increase")
                .replace("pangu", "share")
                .replace("share panru", "share")
                .replace("sollu", "say")
                .replace("pesu", "say")
                .replace("apram", "then")
                .replace("pinbe", "then")
                .replace("call lift chey", "answer call")
                .replace("lift call", "answer call")
                .replace("pick up", "answer call")
                .replace("answer the call", "answer call")
                .replace("call end chey", "end call")
                .replace("cut call", "end call")
                .replace("hang up", "end call")
                .replace("disconnect call", "end call")
                .replace("turn on speaker", "speaker on")
                .replace("turn off speaker", "speaker off")
                .replace("mute call", "mute call")
                .replace("mute mic", "mute call")
                .replace("unmute call", "unmute call")
                .replace("unmute mic", "unmute call")
                .replace("conference call", "merge calls");

        return cmd;
    }
}
