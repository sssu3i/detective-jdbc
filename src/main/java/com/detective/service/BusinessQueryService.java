package com.detective.service;

import com.detective.db.ConnectionManager;

import java.sql.*;

public class BusinessQueryService {

    // Запрос 1: все дела с именем сыщика
    public void casesWithDetectives() throws SQLException {
        String sql = """
                SELECT c.title, c.status, c.priority, d.name, d.specialization
                FROM detective_agency.cases c
                INNER JOIN detective_agency.detectives d ON c.detective_id = d.detective_id
                ORDER BY c.priority DESC
                """;
        System.out.println("\n=== Дела с ответственными сыщиками ===");
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("Дело: %-30s | Статус: %-15s | Приоритет: %d | Сыщик: %s%n",
                        rs.getString("title"),
                        rs.getString("status"),
                        rs.getInt("priority"),
                        rs.getString("name"));
            }
        }
    }

    // Запрос 2: сыщики без дел
    public void detectivesWithoutCases() throws SQLException {
        String sql = """
                SELECT d.detective_id, d.name, d.specialization
                FROM detective_agency.detectives d
                LEFT JOIN detective_agency.cases c ON d.detective_id = c.detective_id
                WHERE c.case_id IS NULL
                """;
        System.out.println("\n=== Сыщики без дел ===");
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("ID: %d | Имя: %s | Специализация: %s%n",
                        rs.getInt("detective_id"),
                        rs.getString("name"),
                        rs.getString("specialization"));
            }
        }
    }

    // Запрос 3: улики с важностью выше среднего
    public void evidenceAboveAverage() throws SQLException {
        String sql = """
                SELECT evidence_id, description, importance
                FROM detective_agency.evidence
                WHERE importance > (SELECT AVG(importance) FROM detective_agency.evidence)
                ORDER BY importance DESC
                """;
        System.out.println("\n=== Улики с важностью выше среднего ===");
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("ID: %d | Улика: %-25s | Важность: %d%n",
                        rs.getInt("evidence_id"),
                        rs.getString("description"),
                        rs.getInt("importance"));
            }
        }
    }

    // Запрос 4: участники которые были допрошены
    public void interrogatedPersons() throws SQLException {
        String sql = """
                SELECT p.name, p.status
                FROM detective_agency.persons p
                WHERE EXISTS (
                    SELECT 1 FROM detective_agency.interrogations i
                    WHERE i.person_id = p.person_id
                )
                """;
        System.out.println("\n=== Участники прошедшие допрос ===");
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("Имя: %-15s | Статус: %s%n",
                        rs.getString("name"),
                        rs.getString("status"));
            }
        }
    }

    // Запрос 5: допросы по делам с приоритетом выше 2
    public void interrogationsByHighPriority() throws SQLException {
        String sql = """
                SELECT c.title, c.priority, d.name AS detective,
                       p.name AS person, p.status, i.interrogation_date, i.notes
                FROM detective_agency.interrogations i
                INNER JOIN detective_agency.cases c ON i.case_id = c.case_id
                INNER JOIN detective_agency.detectives d ON c.detective_id = d.detective_id
                LEFT JOIN detective_agency.persons p ON i.person_id = p.person_id
                WHERE c.priority > 2
                ORDER BY i.interrogation_date ASC
                """;
        System.out.println("\n=== Допросы по приоритетным делам ===");
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("Дело: %-25s | Сыщик: %-12s | Допрошен: %-12s | Дата: %s%n",
                        rs.getString("title"),
                        rs.getString("detective"),
                        rs.getString("person"),
                        rs.getTimestamp("interrogation_date"));
            }
        }
    }
}