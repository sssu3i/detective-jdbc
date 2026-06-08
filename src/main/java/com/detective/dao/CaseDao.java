package com.detective.dao;

import com.detective.db.ConnectionManager;
import com.detective.model.Case;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CaseDao {

    // Получить все дела
    public List<Case> findAll() throws SQLException {
        String sql = "SELECT case_id, detective_id, title, status, priority " +
                "FROM detective_agency.cases ORDER BY priority DESC";
        List<Case> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    // Добавить дело
    public int insert(Case c) throws SQLException {
        String sql = "INSERT INTO detective_agency.cases " +
                "(detective_id, title, status, priority) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getDetectiveId());
            ps.setString(2, c.getTitle());
            ps.setString(3, c.getStatus());
            ps.setInt(4, c.getPriority());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    c.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Не удалось получить сгенерированный ключ");
    }

    // Обновить статус и приоритет
    public boolean updateStatusAndPriority(int caseId, String status, int priority) throws SQLException {
        String sql = "UPDATE detective_agency.cases SET status = ?, priority = ? WHERE case_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, priority);
            ps.setInt(3, caseId);
            return ps.executeUpdate() > 0;
        }
    }

    // Удалить дело
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM detective_agency.cases WHERE case_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Case mapRow(ResultSet rs) throws SQLException {
        return new Case(
                rs.getInt("case_id"),
                rs.getInt("detective_id"),
                rs.getString("title"),
                rs.getString("status"),
                rs.getInt("priority")
        );
    }
    public void deleteDetectiveWithCases(int detectiveId) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false); // начало транзакции
            try {
                // Шаг 1: удаляем дела сыщика
                PreparedStatement deleteCases = conn.prepareStatement(
                        "DELETE FROM detective_agency.cases WHERE detective_id = ?"
                );
                deleteCases.setInt(1, detectiveId);
                int deletedCases = deleteCases.executeUpdate();
                System.out.println("Удалено дел: " + deletedCases);

                // Шаг 2: удаляем самого сыщика
                PreparedStatement deleteDetective = conn.prepareStatement(
                        "DELETE FROM detective_agency.detectives WHERE detective_id = ?"
                );
                deleteDetective.setInt(1, detectiveId);
                deleteDetective.executeUpdate();
                System.out.println("Транзакция: Сыщик удалён");

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
    public void batchInsertEvidence(List<String[]> evidenceList) throws SQLException {
        String sql = "INSERT INTO detective_agency.evidence " +
                "(case_id, description, location, importance) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);

            for (String[] e : evidenceList) {
                ps.setInt(1, Integer.parseInt(e[0]));
                ps.setString(2, e[1]);
                ps.setString(3, e[2]);
                ps.setInt(4, Integer.parseInt(e[3]));
                ps.addBatch();
            }

            ps.executeBatch();
            conn.commit();
            System.out.println("Batch-вставка выполнена успешно");
        }
    }
}