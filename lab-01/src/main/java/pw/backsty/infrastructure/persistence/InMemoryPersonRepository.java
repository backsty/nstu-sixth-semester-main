package pw.backsty.infrastructure.persistence;

import pw.backsty.domain.model.person.ExternalPerson;
import pw.backsty.domain.model.person.Librarian;
import pw.backsty.domain.model.person.Person;
import pw.backsty.domain.model.person.Student;
import pw.backsty.domain.model.person.Teacher;
import pw.backsty.domain.repository.PersonRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory реализация {@link PersonRepository}.
 *
 * <p>
 * Хранит всех участников системы в одном {@link ConcurrentHashMap},
 * различая их по типу через {@code instanceof}.
 * Используется в лабораторной работе вместо базы данных.
 */
public class InMemoryPersonRepository implements PersonRepository {

    private final Map<String, Person> store = new ConcurrentHashMap<>();

    // ── Запись ───────────────────────────────────────────────────────────────

    @Override
    public void save(Person person) {
        store.put(person.getId(), person);
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    // ── Чтение ───────────────────────────────────────────────────────────────

    @Override
    public Optional<Person> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Person> findAll() {
        return new ArrayList<>(store.values());
    }

    // ── Поиск по типу ────────────────────────────────────────────────────────

    @Override
    public List<Student> findAllStudents() {
        return store.values().stream()
                .filter(p -> p instanceof Student)
                .map(p -> (Student) p)
                .toList();
    }

    @Override
    public List<Teacher> findAllTeachers() {
        return store.values().stream()
                .filter(p -> p instanceof Teacher)
                .map(p -> (Teacher) p)
                .toList();
    }

    @Override
    public List<Librarian> findAllLibrarians() {
        return store.values().stream()
                .filter(p -> p instanceof Librarian)
                .map(p -> (Librarian) p)
                .toList();
    }

    @Override
    public List<ExternalPerson> findAllExternalPersons() {
        return store.values().stream()
                .filter(p -> p instanceof ExternalPerson)
                .map(p -> (ExternalPerson) p)
                .toList();
    }

    // ── Поиск по данным ──────────────────────────────────────────────────────

    @Override
    public List<Person> findByNameContaining(String name) {
        String lc = name.toLowerCase();
        return store.values().stream()
                .filter(p -> containsIgnoreCase(p.getLastName(), lc)
                        || containsIgnoreCase(p.getFirstName(), lc)
                        || containsIgnoreCase(p.getPatronymic(), lc))
                .toList();
    }

    @Override
    public Optional<Librarian> findLibrarianByLogin(String login) {
        return store.values().stream()
                .filter(p -> p instanceof Librarian)
                .map(p -> (Librarian) p)
                .filter(l -> l.getLogin().equalsIgnoreCase(login))
                .findFirst();
    }

    @Override
    public List<Student> findStudentsByClassId(String schoolClassId) {
        return store.values().stream()
                .filter(p -> p instanceof Student)
                .map(p -> (Student) p)
                .filter(s -> s.getSchoolClass().getId().equals(schoolClassId))
                .toList();
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    private boolean containsIgnoreCase(String field, String lc) {
        return field != null && field.toLowerCase().contains(lc);
    }
}
