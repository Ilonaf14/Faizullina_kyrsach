package org.example.providersystem.dao;

import org.example.providersystem.db.DatabaseConnection;
import org.example.providersystem.model.Subscriber;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) — класс для работы с таблицей subscribers.
 */
public class SubscriberDAO {

    /**
     * Получает список всех абонентов из БД.
     */
    public List<Subscriber> getAllSubscribers() {
        List<Subscriber> subscribers = new ArrayList<>();
        String sql = "SELECT id, full_name, address, phone, account_number, contract_date FROM subscribers";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Subscriber s = new Subscriber();
                s.setId(rs.getInt("id"));
                s.setFullName(rs.getString("full_name"));
                s.setAddress(rs.getString("address"));
                s.setPhone(rs.getString("phone"));
                s.setAccountNumber(rs.getString("account_number"));
                s.setContractDate(rs.getObject("contract_date", LocalDate.class));
                subscribers.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return subscribers;
    }
}