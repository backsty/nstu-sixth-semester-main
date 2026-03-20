package pw.backsty.domain.repository;

import java.util.List;
import java.util.Optional;

import pw.backsty.domain.model.person.ExternalPerson;
import pw.backsty.domain.model.person.Librarian;
import pw.backsty.domain.model.person.Person;
import pw.backsty.domain.model.person.Student;
import pw.backsty.domain.model.person.Teacher;

/**
 * Репозиторий участников системы (читателей и сотрудников).
 *
 * <p>
 * Интерфейс принадлежит слою domain — реализации находятся
 * в {@code infrastructure.persistence}.
 */
public interface PersonRepository {

    // ── Запись ───────────────────────────────────────────────────────────────

    /** Сохранить нового участника или обновить существующего. */
    void save(Person person);

    /** Удалить участника по идентификатору. */
    void delete(String id);

    // ── Чтение ───────────────────────────────────────────────────────────────

    /** Найти по внутреннему ID. */
    Optional<Person> findById(String id);

    /** Вернуть всех участников. */
    List<Person> findAll();

    // ── Поиск по типу ────────────────────────────────────────────────────────

    /** Все ученики. */
    List<Student> findAllStudents();

    /** Все преподаватели. */
    List<Teacher> findAllTeachers();

    /** Все библиотекари. */
    List<Librarian> findAllLibrarians();

    /** Все сторонние лица. */
    List<ExternalPerson> findAllExternalPersons();

    // ── Поиск по данным ──────────────────────────────────────────────────────

    /**
     * Поиск по фрагменту ФИО (регистронезависимо).
     * Ищет по firstName, lastName и patronymic.
     */
    List<Person> findByNameContaining(String name);

    /**
     * Поиск библиотекаря по логину.
     * Используется при входе в систему.
     */
    Optional<Librarian> findLibrarianByLogin(String login);

    /**
     * Все ученики указанного класса.
     * Используется при формировании комплекта учебников.
     */
    List<Student> findStudentsByClassId(String schoolClassId);
}
