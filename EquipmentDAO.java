package org.example.providersystem.dao;

import org.example.providersystem.db.DatabaseConnection;
import org.example.providersystem.model.Equipment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO {

    public List<Equipment> getAllEquipment() {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT id, device_name, serial_number, mac_address, device_type, status, price FROM equipment";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Equipment e = new Equipment();
                e.setId(rs.getInt("id"));
                e.setDeviceName(rs.getString("device_name"));
                e.setSerialNumber(rs.getString("serial_number"));
                e.setMacAddress(rs.getString("mac_address"));
                e.setDeviceType(rs.getString("device_type"));
                e.setStatus(rs.getString("status"));
                e.setPrice(rs.getBigDecimal("price"));
                list.add(e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}