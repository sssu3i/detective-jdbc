-- Детективное агентство
DROP SCHEMA IF EXISTS detective_agency CASCADE;
CREATE SCHEMA detective_agency;

-- 1. detectives
CREATE TABLE detective_agency.detectives (
    detective_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100)
);

insert into detective_agency.detectives(name, specialization) values
('Максим', 'Незаконные денежные махинации'),
('Антон', 'Кибер-Преступления'),
('Каролина', 'Незаконные махинации недвижимостью'),
('Федор', 'Заказные убийства'),
('Маргарита', NULL);

-- 2. persons
CREATE TABLE detective_agency.persons (
    person_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    passport VARCHAR(50),
    appearance TEXT,
    motive TEXT,
    alibi TEXT,
    status TEXT default 'UNKNOWN',
    CONSTRAINT uq_passport UNIQUE (passport)
);

insert into detective_agency.persons (name, passport, appearance, motive, alibi, status) values
('Карина', '8021445678', 'Русые волосы, зеленые глаза, рост средний','ненавидит свою подругу', 'не сидит в соцсетях', 'главный подозреваемый'),
('Никита', '8032566788', 'Каштановые волосы, голубые глаза, рост выше среднего','общается с Кариной', 'не знает о ее подруге', 'подозреваемый'),
('Айлина', '8044792345', 'Блондинка, коричневые глаза, рост средний', NULL, NULL, 'жертва'),
('Вероника', '7356122367', 'Черные волосы, черные глаза, рост выше среднего, есть пирсинг губы', NULL, 'лучшая подруга жертвы', 'свидетель'),
('Зинаида','2947262189','Бордовый цвет волос, голубые глаза, рост низкий','нужны были деньги на дорогие украшения','действовала под влиянием мошенников', 'главный подозреваемый'),
('Игорь','2394583461','Каштановые волосы, коричневые глаза, рост средний',NULL, NULL, 'жертва'),
('Геннадиий', '8965455821', 'Блондин, зеленые глаза, рост выше среднего',NULL, 'парень жертвы', 'свидетель');

-- Задание 3.1 
SELECT * 
FROM detective_agency.persons;
--Задание 3.2
SELECT name, status, passport
FROM detective_agency.persons;
-- Задание 3.4
SELECT *
FROM detective_agency.persons
WHERE name = 'Карина';
--Задание 4.1
SELECT *
FROM detective_agency.persons
WHERE status = 'главный подозреваемый'
  AND motive IS NOT NULL;
--Задание 4.2
SELECT *
FROM detective_agency.persons
WHERE status = 'жертва'
   OR status = 'свидетель';
--Задание 4.3
SELECT *
FROM detective_agency.persons
WHERE motive IS NULL;
-- 3. cases
CREATE TABLE detective_agency.cases (
    case_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    detective_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    status VARCHAR(30) NOT NULL,
    priority INT NOT NULL,
    CONSTRAINT chk_cases_priority CHECK (priority > 0),
    CONSTRAINT fk_cases_detectives
        FOREIGN KEY (detective_id)
        REFERENCES detective_agency.detectives(detective_id)
        ON DELETE RESTRICT
);

insert into detective_agency.cases (detective_id, title, status, priority) values
(1, 'Кибербуллинг','расследуется', 1),
(2, 'Обман с покупкой квартиры','расследуется',2),
(3, 'Покушение на человека','в тупике', 3),
(4, 'Отмыв денег','в тупике', 4),
(5, 'Покушение на имущество','в тупике', 5);
-- Задание 3.3
SELECT *
FROM detective_agency.cases
WHERE priority > 2;
--Задание 4.4
SELECT *
FROM detective_agency.cases
WHERE priority > 1
ORDER BY priority DESC
LIMIT 3;

-- 4. evidence
CREATE TABLE detective_agency.evidence (
    evidence_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    case_id INT NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(255),
    importance INT,
    CONSTRAINT chk_evidence_importance CHECK (importance >= 0),
    CONSTRAINT fk_evidence_cases
        FOREIGN KEY (case_id)
        REFERENCES detective_agency.cases(case_id)
        ON DELETE CASCADE
);

INSERT INTO detective_agency.evidence (case_id, description, location, importance) VALUES
(1, 'Переписка с угрозами', 'Телефон жертвы', 5),
(1, 'IP-лог входов', 'Сервер провайдера', 8),
(2, 'Поддельный договор', 'Квартира жертвы', 9),
(2, 'Перевод денег', 'Банк', 7),
(3, 'Следы борьбы', 'Дом жертвы', 6),
(4, 'Банковские счета', 'База банка', 10),
(5, 'Поврежденная машина', 'Парковка', 4);

-- 5. case_persons
CREATE TABLE detective_agency.case_persons (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    case_id INT NOT NULL,
    person_id INT NOT NULL,
    role VARCHAR(30) NOT NULL,
    CONSTRAINT fk_case_persons_cases
        FOREIGN KEY (case_id)
        REFERENCES detective_agency.cases(case_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_case_persons_persons
        FOREIGN KEY (person_id)
        REFERENCES detective_agency.persons(person_id)
        ON DELETE CASCADE
);

-- 6. evidence_persons
CREATE TABLE detective_agency.evidence_persons (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    evidence_id INT NOT NULL,
    person_id INT NOT NULL,
    CONSTRAINT fk_evidence_persons_evidence
        FOREIGN KEY (evidence_id)
        REFERENCES detective_agency.evidence(evidence_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_evidence_persons_persons
        FOREIGN KEY (person_id)
        REFERENCES detective_agency.persons(person_id)
        ON DELETE CASCADE
);

INSERT INTO detective_agency.evidence_persons (evidence_id, person_id) VALUES
(1, 1),
(1, 2),
(2, 2),
(3, 3),
(4, 5),
(5, 6),
(6, 4);

-- 7. interrogations
CREATE TABLE detective_agency.interrogations (
    interrogation_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    case_id INT NOT NULL,
    person_id INT NOT NULL,
    interrogation_date TIMESTAMP NOT NULL,
    notes TEXT,
    CONSTRAINT fk_interrogations_cases
        FOREIGN KEY (case_id)
        REFERENCES detective_agency.cases(case_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_interrogations_persons
        FOREIGN KEY (person_id)
        REFERENCES detective_agency.persons(person_id)
        ON DELETE CASCADE
);

INSERT INTO detective_agency.interrogations (case_id, person_id, interrogation_date, notes) VALUES
(1, 1, '2026-04-20 10:00:00', 'Отрицает вину'),
(1, 2, '2026-04-20 11:00:00', 'Путается в показаниях'),
(2, 3, '2026-04-21 09:30:00', 'Жертва недвижимости'),
(2, 5, '2026-04-21 10:30:00', 'Имеет финансовый мотив'),
(3, 6, '2026-04-22 12:00:00', 'Потеря памяти после нападения'),
(4, 4, '2026-04-23 14:00:00', 'Связи со счетами'),
(5, 7, '2026-04-24 16:00:00', 'Свидетель происшествия');
--Задание 5.2
SELECT 
    description,
    importance,
    importance * 2 AS doubled_importance
FROM detective_agency.evidence;
--Задание 5.3
SELECT 
    CONCAT_WS(' | ', name, status, passport) AS person_info
FROM detective_agency.persons;

--8.1.1
update detective_agency.persons set appearance = 'блондинка' where person_id = 1;
--8.1.2 
update detective_agency.persons SET passport = '7356122267' WHERE person_id = 4 returning passport;
--8.1.3
update detective_agency.cases
set status = 'в тупике', priority = 4 where detective_id = 4;
--8.2
select passport from detective_agency.persons;
update detective_agency.persons SET passport = '8032566798' WHERE status = 'подозреваемый';
--8.3.1
DELETE FROM detective_agency.cases WHERE detective_id = 3;
DELETE FROM detective_agency.detectives WHERE detective_id = 3 RETURNING *;
--8.3.2
delete from detective_agency.persons where status like 'под%' returning *;
--8.4.1
-- DELETE FROM detective_agency.detectives WHERE detective_id = 1;
-- ТЕКСТ ОШИБКИ:
-- ERROR:  update or delete on table "detectives" violates foreign key constraint
--         "fk_cases_detectives" on table "cases"
-- DETAIL:  Key (detective_id)=(1) is still referenced from table "cases".
-- SQLSTATE: 23503
--8.4.2
DELETE FROM detective_agency.cases
WHERE detective_id = 4
RETURNING *;

DELETE FROM detective_agency.detectives
WHERE detective_id = 4
RETURNING *;
--8.5
TRUNCATE TABLE detective_agency.persons CASCADE;

INSERT INTO detective_agency.persons (name, passport, appearance, motive, alibi, status) VALUES
('Миньон', '1117778888', 'Желтый и круглый', 'Хотел съесть все бананы', 'Был дома', 'подозреваемый');
SELECT person_id, name FROM detective_agency.persons;

--9.1.1
SELECT 
    c.title        AS название_дела,
    c.status       AS статус_дела,
    c.priority     AS приоритет,
    d.name         AS детектив,
    d.specialization AS специализация
FROM detective_agency.cases AS c
INNER JOIN detective_agency.detectives AS d
    ON c.detective_id = d.detective_id;
--9.1.2
SELECT 
    p.name          AS персона,
    p.status        AS роль_в_деле,
    e.description   AS улика,
    e.importance    AS важность
FROM detective_agency.persons AS p
INNER JOIN detective_agency.evidence_persons AS ep
    ON p.person_id = ep.person_id
INNER JOIN detective_agency.evidence AS e
    ON ep.evidence_id = e.evidence_id
ORDER BY e.importance DESC;
--9.2.1
SELECT 
    d.name              AS детектив,
    d.specialization    AS специализация,
    c.title             AS дело,
    c.status            AS статус
FROM detective_agency.detectives AS d
LEFT JOIN detective_agency.cases AS c
    ON d.detective_id = c.detective_id;
--9.2.2
SELECT 
    d.detective_id,
    d.name           AS детектив,
    d.specialization AS специализация
FROM detective_agency.detectives AS d
LEFT JOIN detective_agency.cases AS c
    ON d.detective_id = c.detective_id
WHERE c.case_id IS NULL;
--9.3.1
SELECT 
    evidence_id,
    description     AS улика,
    importance      AS важность
FROM detective_agency.evidence
WHERE importance > (
    SELECT AVG(importance) 
    FROM detective_agency.evidence
);
--9.3.2
SELECT 
    p.name      AS персона,
    p.status    AS статус,
    p.motive    AS мотив
FROM detective_agency.persons AS p
WHERE p.person_id IN (
    SELECT ep.person_id
    FROM detective_agency.evidence_persons AS ep
    INNER JOIN detective_agency.evidence AS e
        ON ep.evidence_id = e.evidence_id
    WHERE e.location = 'Телефон жертвы'
);
--9.4.1
SELECT 
    p.name      AS персона,
    p.status    AS статус
FROM detective_agency.persons AS p
WHERE EXISTS (
    SELECT 1
    FROM detective_agency.interrogations AS i
    WHERE i.person_id = p.person_id
);
--9.4.2
SELECT 
    c.title     AS дело,
    c.status    AS статус,
    c.priority  AS приоритет,
    (
        SELECT d.name 
        FROM detective_agency.detectives AS d
        WHERE d.detective_id = c.detective_id
    )           AS детектив
FROM detective_agency.cases AS c;
--9.5
--все допросы по делам с приоритетом выше 2, включая имя персоны, её статус и детектива ведущего дело, сортировка от ранних к поздним по дате допроса
SELECT 
    c.title             AS дело,
    c.priority          AS приоритет,
    d.name              AS детектив,
    p.name              AS допрошенный,
    p.status            AS статус_персоны,
    i.interrogation_date AS дата_допроса,
    i.notes             AS заметки
FROM detective_agency.interrogations AS i
INNER JOIN detective_agency.cases AS c
    ON i.case_id = c.case_id
INNER JOIN detective_agency.detectives AS d
    ON c.detective_id = d.detective_id
LEFT JOIN detective_agency.persons AS p
    ON i.person_id = p.person_id
WHERE c.priority > 2
ORDER BY i.interrogation_date ASC;





