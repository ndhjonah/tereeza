package com.tereeza.user;

public final class PhoneNumbers {

    public static final String INPUT_PATTERN = "^(\\+256|0)7\\d{8}$";

    private PhoneNumbers() {
    }

    public static String normalise(String input) {
        return input.startsWith("0") ? "+256" + input.substring(1) : input;
    }
}
