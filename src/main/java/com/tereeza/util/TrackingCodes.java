package com.tereeza.util;

import com.tereeza.config.TereezaProperties;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TrackingCodes {

    private static final String ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";
    static final int LENGTH = 12;

    private final byte[] pepper;

    @Autowired
    TrackingCodes(TereezaProperties properties) {
        this(properties.security().codePepper().getBytes(StandardCharsets.UTF_8));
    }

    TrackingCodes(byte[] pepper) {
        this.pepper = pepper.clone();
    }

    public String generate(UUID submissionId, int attempt) {
        byte[] mac = Hmac.sha256(pepper, "code:" + submissionId + ":" + attempt);
        long bits = ByteBuffer.wrap(mac).getLong();
        StringBuilder code = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            int shift = 64 - 5 * (i + 1);
            code.append(ALPHABET.charAt((int) ((bits >>> shift) & 31)));
        }
        return code.toString();
    }

    public String hash(String code) {
        return Hmac.sha256Hex(pepper, "hash:" + code);
    }

    public static String display(String code) {
        return code.substring(0, 4) + "-" + code.substring(4, 8) + "-" + code.substring(8);
    }

    public static Optional<String> normalise(String input) {
        if (input == null) {
            return Optional.empty();
        }
        StringBuilder cleaned = new StringBuilder(LENGTH);
        for (char c : input.toUpperCase().toCharArray()) {
            if (c == '-' || Character.isWhitespace(c)) {
                continue;
            }
            char mapped = switch (c) {
                case 'O' -> '0';
                case 'I', 'L' -> '1';
                default -> c;
            };
            if (ALPHABET.indexOf(mapped) < 0 || cleaned.length() == LENGTH) {
                return Optional.empty();
            }
            cleaned.append(mapped);
        }
        return cleaned.length() == LENGTH ? Optional.of(cleaned.toString()) : Optional.empty();
    }
}