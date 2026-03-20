package pw.backsty.domain.model.person;

/**
 * Стороннее лицо — читатель, не являющийся учеником или сотрудником школы.
 * Например: родитель, выпускник, житель района.
 */
public class ExternalPerson extends Person {

    private String organisation; // место работы или учёбы (необязательно)
    private String documentId; // номер паспорта или иного удостоверения

    public ExternalPerson(String firstName, String lastName) {
        super(firstName, lastName);
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Возвращает строку вида: «Козлов К.К. (Родитель)»
     * или «Козлов К.К.» если организация не указана.
     */
    public String getDisplayInfo() {
        if (organisation != null && !organisation.isBlank()) {
            return "%s (%s)".formatted(getShortName(), organisation);
        }
        return getShortName();
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getOrganisation() {
        return organisation;
    }

    public void setOrganisation(String v) {
        this.organisation = v;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String v) {
        this.documentId = v;
    }
}
