package pw.backsty.domain.model.education;

import java.util.Objects;
import java.util.UUID;

/**
 * Учебный предмет школы (математика, физика, русский язык и т.д.).
 *
 * <p>
 * Используется для привязки учебников к предмету и для указания
 * какие предметы ведёт {@link pw.backsty.domain.model.person.Teacher}.
 */
public class Subject {

    private final String id;
    private String name;
    private String description;

    public Subject(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = Objects.requireNonNull(name, "Название предмета не может быть null");
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        this.name = Objects.requireNonNull(v, "Название предмета не может быть null");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String v) {
        this.description = v;
    }

    // ── Object ────────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Subject s))
            return false;
        return id.equals(s.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
