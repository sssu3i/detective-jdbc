package com.detective.dao;
import com.detective.db.ConnectionManager;
import com.detective.model.Person;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PersonDao {

    // Получить всех участников
    public List<Person> findAll() throws SQLException {
        String sql = "SELECT person_id, name, passport, appearance, motive, alibi, status " +
                "FROM detective_agency.persons ORDER BY person_id";
        List<Person> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    // Найти по ID
    public Optional<Person> findById(int id) throws SQLException {
        String sql = "SELECT person_id, name, passport, appearance, motive, alibi, status " +
                "FROM detective_agency.persons WHERE person_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // Найти по статусу
    public List<Person> findByStatus(String status) throws SQLException {
        String sql = "SELECT person_id, name, passport, appearance, motive, alibi, status " +
                "FROM detective_agency.persons WHERE status = ?";
        List<Person> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    // Добавить участника
    public int insert(Person person) throws SQLException {
        String sql = "INSERT INTO detective_agency.persons " +
                "(name, passport, appearance, motive, alibi, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, person.getName());
            ps.setString(2, person.getPassport());
            ps.setString(3, person.getAppearance());
            ps.setString(4, person.getMotive());
            ps.setString(5, person.getAlibi());
            ps.setString(6, person.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    person.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Не удалось получить сгенерированный ключ");
    }

    // Обновить внешность
    public boolean updateAppearance(int id, String appearance) throws SQLException {
        String sql = "UPDATE detective_agency.persons SET appearance = ? WHERE person_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, appearance);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Удалить участника
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM detective_agency.persons WHERE person_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Person mapRow(ResultSet rs) throws SQLException {
        return new Person(
                rs.getInt("person_id"),
                rs.getString("name"),
                rs.getString("passport"),
                rs.getString("appearance"),
                rs.getString("motive"),
                rs.getString("alibi"),
                rs.getString("status")
        );
    }
}