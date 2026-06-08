package com.detective;

import com.detective.dao.CaseDao;
import com.detective.dao.DetectiveDao;
import com.detective.dao.PersonDao;
import com.detective.db.ConnectionManager;
import com.detective.model.Case;
import com.detective.model.Detective;
import com.detective.model.Person;
import com.detective.service.BusinessQueryService;

import java.sql.SQLException;

public class Main {

    public static void main(String[] args) throws Exception {

        DetectiveDao detectiveDao = new DetectiveDao();
        PersonDao personDao = new PersonDao();
        CaseDao caseDao = new CaseDao();
        BusinessQueryService queryService = new BusinessQueryService();

        // CRUD: Сыщики
        System.out.println("=== Все сыщики ===");
        detectiveDao.findAll().forEach(System.out::println);

        // INSERT нового сыщика
        Detective newDetective = new Detective("Алексей", "Кибербезопасность");
        int newId = detectiveDao.insert(newDetective);
        System.out.println("\nДобавлен сыщик с id=" + newId);

        // UPDATE
        newDetective.setSpecialization("Финансовые преступления");
        detectiveDao.update(newDetective);
        System.out.println("Специализация обновлена: " + detectiveDao.findById(newId));

        // DELETE
        detectiveDao.delete(newId);
        System.out.println("Сыщик id=" + newId + " удалён");

        // ── CRUD: Участники ──
        System.out.println("\n=== Главные подозреваемые ===");
        personDao.findByStatus("главный подозреваемый").forEach(System.out::println);

        // UPDATE внешности
        personDao.updateAppearance(1, "Блондинка, зелёные глаза");
        System.out.println("Внешность обновлена");

        // CRUD: Дела
        System.out.println("\n=== Все дела ===");
        caseDao.findAll().forEach(System.out::println);

        // UPDATE статуса
        caseDao.updateStatusAndPriority(1, "в тупике", 5);
        System.out.println("Статус дела обновлён");

        // Бизнес-запросы
        queryService.casesWithDetectives();
        queryService.detectivesWithoutCases();
        queryService.evidenceAboveAverage();
        queryService.interrogatedPersons();
        queryService.interrogationsByHighPriority();

        // Транзакция
        try {
            caseDao.deleteDetectiveWithCases(1); // 1 - ID сыщика
            System.out.println("Удаление выполнено успешно");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        ConnectionManager.close();
    }
}
