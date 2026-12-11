package org.example.providersystem.dao;

import org.example.providersystem.db.DatabaseConnection;
import org.example.providersystem.model.Tariff;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TariffDAO {
    public List<Tariff> getAllTariffs() {
        List<Tariff> tariffs = new ArrayList<>();
        String sql = "SELECT id, name, speed_in, speed_out, monthly_fee FROM tariffs";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Tariff t = new Tariff();
                t.setId(rs.getInt("id"));
                t.setName(rs.getString("name"));
                t.setSpeedIn(rs.getString("speed_in"));
                t.setSpeedOut(rs.getString("speed_out"));
                t.setMonthlyFee(rs.getBigDecimal("monthly_fee"));
                tariffs.add(t);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return tariffs;
    }
}