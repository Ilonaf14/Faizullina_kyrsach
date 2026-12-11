package org.example.providersystem.dao;

import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Расписание подключений.
 * Рабочий день 10:00–19:00, окно = 1 час (начало с 10 до 18).
 * Окно занято, если на него есть заявка со статусом != 'закрыта'.
 */
public class ScheduleDAO {

    public static final int WORK_START = 10;
    public static final int WORK_END = 19;

    /** Красивая подпись окна: 10:00 – 11:00 */
    public static String label(int hour) {
        return String.format("%02d:00 – %02d:00", hour, hour + 1);
    }

    /** Все окна рабочего дня */
    public static List<Integer> allHours() {
        List<Integer> hours = new ArrayList<>();
        for (int h = WORK_START; h < WORK_END; h++) hours.add(h);
        return hours;
    }

    /** Занятые окна: час -> "ФИО (адрес) [статус]" */
    public Map<Integer, String> busySlots(LocalDate date) {
        Map<Integer, String> busy = new LinkedHashMap<>();
        if (date == null) return busy;

        String sql = "SELECT visit_hour, full_name, address, status FROM requests " +
                "WHERE visit_date = ? AND visit_hour IS NOT NULL AND status <> 'закрыта' " +
                "ORDER BY visit_hour";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                busy.put(rs.getInt("visit_hour"),
                        rs.getString("full_name") + " — " + rs.getString("address")
                                + " [" + rs.getString("status") + "]");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return busy;
    }

    /** Свободные окна на дату (прошедшие часы сегодня тоже убираем) */
    public List<Integer> freeHours(LocalDate date) {
        List<Integer> free = new ArrayList<>();
        if (date == null) return free;

        Map<Integer, String> busy = busySlots(date);
        boolean today = date.isEqual(LocalDate.now());
        int nowHour = LocalTime.now().getHour();

        for (int h : allHours()) {
            if (busy.containsKey(h)) continue;
            if (today && h <= nowHour) continue;
            free.add(h);
        }
        return free;
    }

    /** Проверка перед сохранением: окно ещё свободно? */
    public boolean isFree(LocalDate date, int hour) {
        return freeHours(date).contains(hour);
    }
}