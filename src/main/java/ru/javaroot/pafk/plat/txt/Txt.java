package ru.javaroot.pafk.plat.txt;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;

public final class Txt {
    private static final Pattern BARE_HEX = Pattern.compile("&([0-9A-Fa-f]{6})");
    private static final LegacyComponentSerializer AMP_SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private Txt() {
    }

    public static String normalizeHex(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        Matcher m = BARE_HEX.matcher(raw);
        if (!m.find()) {
            return raw;
        }
        StringBuilder out = new StringBuilder(raw.length() + 8);
        do {
            m.appendReplacement(out, "&#" + m.group(1));
        } while (m.find());
        m.appendTail(out);
        return out.toString();
    }

    public static Sub text(String key, Object val) {
        return new Sub(key, String.valueOf(val), false);
    }

    public static Sub color(String key, String val) {
        return new Sub(key, val == null ? "" : val, true);
    }

    public static Component parse(String raw, Sub... subs) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }
        Component comp = AMP_SERIALIZER.deserialize(normalizeHex(raw));
        if (subs != null) {
            for (Sub s : subs) {
                Component rep = s.colored()
                        ? AMP_SERIALIZER.deserialize(normalizeHex(s.val()))
                        : Component.text(s.val());
                comp = comp.replaceText(TextReplacementConfig.builder()
                        .matchLiteral(s.key())
                        .replacement(rep)
                        .build());
            }
        }
        return comp;
    }

    public static void send(CommandSender snd, String raw, Sub... subs) {
        if (raw == null || raw.isEmpty()) {
            return;
        }
        snd.sendMessage(parse(raw, subs));
    }

    public record Sub(String key, String val, boolean colored) {
    }
}
