package com.tereeza.util;

public final class PhoneNumbers {

    private PhoneNumbers() {
    }

    public static boolean isValid(String input) {
        String digits;
        if (input.startsWith("+256")) {
            digits = input.substring(4);
        } else if (input.startsWith("0")) {
            digits = input.substring(1);
        } else {
            return false;
        }
        if (digits.length() != 9 || digits.charAt(0) != '7') {
            return false;
        }
        for (char c : digits.toCharArray()) {
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public static String normalise(String input) {
        return input.startsWith("0") ? "+256" + input.substring(1) : input;
    }
}