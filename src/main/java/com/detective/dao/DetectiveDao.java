package com.detective.dao;

import com.detective.db.ConnectionManager;
import com.detective.model.Detective;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DetectiveDao {

    // Получить всех сыщиков
    public List<Detective> findAll() throws SQLException {
        String sql = "SELECT detective_id, name, specialization " +
                "FROM detective_agency.detectives ORDER BY detective_id";
        List<Detective> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    // Найти сыщика по ID
    public Optional<Detective> findById(int id) throws SQLException {
        String sql = "SELECT detective_id, name, specialization " +
                "FROM detective_agency.detectives WHERE detective_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // Добавить нового сыщика
    public int insert(Detective detective) throws SQLException {
        String sql = "INSERT INTO detective_agency.detectives (name, specialization) " +
                "VALUES (?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, detective.getName());
            ps.setString(2, detective.getSpecialization());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    detective.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Не удалось получить сгенерированный ключ");
    }

    // Обновить данные сыщика
    public boolean update(Detective detective) throws SQLException {
        String sql = "UPDATE detective_agency.detectives " +
                "SET name = ?, specialization = ? WHERE detective_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, detective.getName());
            ps.setString(2, detective.getSpecialization());
            ps.setInt(3, detective.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Удалить сыщика
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM detective_agency.detectives WHERE detective_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Detective mapRow(ResultSet rs) throws SQLException {
        return new Detective(
                rs.getInt("detective_id"),
                rs.getString("name"),
                rs.getString("specialization")
        );
    }
}