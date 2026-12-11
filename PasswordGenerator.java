package org.example.providersystem.util;

import java.security.SecureRandom;

/**
 * Генератор случайных паролей.
 * Длина 12 символов: буквы + цифры + спецсимволы.
 */
public final class PasswordGenerator {

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%&*";
    private static final String ALL = UPPER + LOWER + DIGITS + SPECIAL;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordGenerator() {}

    /** Генерирует пароль длиной 12 символов */
    public static String generate() {
        return generate(12);
    }

    /** Генерирует пароль заданной длины */
    public static String generate(int length) {
        if (length < 8) length = 8;
        if (length > 20) length = 20;

        StringBuilder sb = new StringBuilder(length);
        // Обязательно по одному символу каждого типа
        sb.append(UPPER.charAt(RANDOM.nextInt(UPPER.length())));
        sb.append(LOWER.charAt(RANDOM.nextInt(LOWER.length())));
        sb.append(DIGITS.charAt(RANDOM.nextInt(DIGITS.length())));
        sb.append(SPECIAL.charAt(RANDOM.nextInt(SPECIAL.length())));

        // Остальные символы — случайные
        for (int i = 4; i < length; i++) {
            sb.append(ALL.charAt(RANDOM.nextInt(ALL.length())));
        }

        // Перемешиваем
        char[] chars = sb.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char tmp = chars[i];
            chars[i] = chars[j];
            chars[j] = tmp;
        }
        return new String(chars);
    }
}