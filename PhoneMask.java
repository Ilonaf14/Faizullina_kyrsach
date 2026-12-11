package org.example.providersystem.ui;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/**
 * Поле телефона с фиксированной маской +7 (9XX) XXX-XX-XX.
 * Цифра 9 после +7 ( всегда присутствует — пользователь вводит только 9 цифр номера.
 */
public final class PhoneMask {

    private PhoneMask() {}

    /** Создаёт поле с маской +7 (9...) */
    public static TextField create() {
        TextField field = new TextField("+7 (9");
        field.setPromptText("+7 (9XX) XXX-XX-XX");
        field.setPrefWidth(300);

        field.setTextFormatter(new TextFormatter<String>(change -> {
            if (!change.isContentChange()) {
                return change;
            }

            // Собираем все цифры из нового текста
            String raw = change.getControlNewText();
            String rawDigits = raw.replaceAll("\\D", "");

            // Если начали с 8 — заменяем на 7
            if (rawDigits.startsWith("8")) {
                rawDigits = "7" + rawDigits.substring(1);
            }
            // Если не начинается с 7 — добавляем
            if (!rawDigits.startsWith("7")) {
                rawDigits = "7" + rawDigits;
            }

            // Вторая цифра ВСЕГДА 9 (фиксированная)
            if (rawDigits.length() >= 2 && rawDigits.charAt(1) != '9') {
                rawDigits = "79" + rawDigits.substring(2);
            } else if (rawDigits.length() == 1) {
                rawDigits = "79";
            }

            // Максимум 11 цифр: 7 + 9 + 9 цифр номера
            if (rawDigits.length() > 11) {
                rawDigits = rawDigits.substring(0, 11);
            }

            String formatted = format(rawDigits);

            // Сохраняем позицию курсора
            int caretInRaw = Math.min(change.getCaretPosition(), raw.length());
            int digitsBefore = raw.substring(0, caretInRaw).replaceAll("\\D", "").length();
            int pos = positionAfterDigits(formatted, digitsBefore);

            change.setText(formatted);
            change.setRange(0, change.getControlText().length());
            change.setCaretPosition(pos);
            change.setAnchor(pos);
            return change;
        }));

        return field;
    }

    /** Получить только цифры из поля */
    public static String digits(TextField field) {
        return field.getText().replaceAll("\\D", "");
    }

    /** Проверка полноты: ровно 11 цифр (7 + 9XXXXXXXXX) */
    public static boolean isComplete(TextField field) {
        return digits(field).length() == 11;
    }

    /** Компактный вид для БД: +7(9XX)XXX-XX-XX */
    public static String compact(TextField field) {
        String d = digits(field);
        if (d.length() < 11) return d;
        return "+7(" + d.substring(1, 4) + ")" + d.substring(4, 7)
                + "-" + d.substring(7, 9) + "-" + d.substring(9, 11);
    }

    /** Загрузить существующий номер в поле */
    public static void setDigits(TextField field, String anyPhone) {
        String d = anyPhone == null ? "" : anyPhone.replaceAll("\\D", "");
        if (d.startsWith("8")) d = "7" + d.substring(1);
        if (!d.startsWith("7")) d = "7" + d;
        // Вторая цифра всегда 9
        if (d.length() >= 2 && d.charAt(1) != '9') {
            d = "79" + d.substring(2);
        }
        if (d.length() > 11) d = d.substring(0, 11);
        field.setText(format(d));
    }

    /** Форматирование: +7 (9XX) XXX-XX-XX */
    private static String format(String digits) {
        if (digits.isEmpty()) return "+7 (9";
        if (digits.length() == 1) return "+7 (9";

        // digits[0] = 7, digits[1] = 9 (фиксировано)
        String code = digits.substring(2, Math.min(4, digits.length())); // 2 цифры кода после 9
        String part1 = digits.length() > 4 ? digits.substring(4, Math.min(7, digits.length())) : "";
        String part2 = digits.length() > 7 ? digits.substring(7, Math.min(9, digits.length())) : "";
        String part3 = digits.length() > 9 ? digits.substring(9, Math.min(11, digits.length())) : "";

        StringBuilder sb = new StringBuilder("+7 (9");
        sb.append(code);
        if (code.length() == 2) sb.append(')');
        if (!part1.isEmpty()) sb.append(' ').append(part1);
        if (!part2.isEmpty()) sb.append('-').append(part2);
        if (!part3.isEmpty()) sb.append('-').append(part3);
        return sb.toString();
    }

    /** Найти позицию в отформатированной строке после N цифр */
    private static int positionAfterDigits(String s, int count) {
        if (count <= 0) return 0;
        int seen = 0;
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i)) && ++seen == count) {
                return i + 1;
            }
        }
        return s.length();
    }
}