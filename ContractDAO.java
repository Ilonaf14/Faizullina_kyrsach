package org.example.providersystem.dao;

import org.example.providersystem.db.DatabaseConnection;
import org.example.providersystem.model.Contract;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ContractDAO {
    public List<Contract> getAllContracts() {
        List<Contract> list = new ArrayList<>();
        String sql = "SELECT c.id, c.subscriber_id, s.full_name, c.tariff_id, t.name AS tariff_name, " +
                "c.equipment_id, e.device_name, c.contract_date, c.ip_address, c.status " +
                "FROM contracts c " +
                "JOIN subscribers s ON c.subscriber_id = s.id " +
                "JOIN tariffs t ON c.tariff_id = t.id " +
                "LEFT JOIN equipment e ON c.equipment_id = e.id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Contract c = new Contract();
                c.setId(rs.getInt("id"));
                c.setSubscriberId(rs.getInt("subscriber_id"));
                c.setSubscriberName(rs.getString("full_name"));
                c.setTariffId(rs.getInt("tariff_id"));
                c.setTariffName(rs.getString("tariff_name"));
                int eqId = rs.getInt("equipment_id");
                c.setEquipmentId(rs.wasNull() ? null : eqId);
                c.setEquipmentName(rs.getString("device_name"));
                c.setContractDate(rs.getObject("contract_date", LocalDate.class));
                c.setIpAddress(rs.getString("ip_address"));
                c.setStatus(rs.getString("status"));
                list.add(c);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}