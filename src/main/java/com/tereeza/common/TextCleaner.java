package com.tereeza.common;

import java.text.Normalizer;

public final class TextCleaner {

    private TextCleaner() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            return null;
        }
        String normalised = Normalizer.normalize(raw, Normalizer.Form.NFC);
        StringBuilder out = new StringBuilder(normalised.length());
        normalised.codePoints()
                .filter(TextCleaner::isAllowed)
                .forEach(out::appendCodePoint);
        String result = out.toString().strip();
        return result.isEmpty() ? null : result;
    }

    private static boolean isAllowed(int codePoint) {
        if (codePoint == '\n') {
            return true;
        }
        if (Character.isISOControl(codePoint)) {
            return false;
        }

        boolean bidiOverride = (codePoint >= 0x202A && codePoint <= 0x202E)
                || (codePoint >= 0x2066 && codePoint <= 0x2069);
        return !bidiOverride;
    }
}
