package pw.backsty.domain.model.book;

/**
 * Раздел систематического каталога библиотеки.
 * Основан на Библиотечно-библиографической классификации (ББК).
 */
public enum CatalogSection {

    GENERAL("Общий отдел"),
    MATHEMATICS("Математика"),
    PHYSICS("Физика"),
    CHEMISTRY("Химия"),
    BIOLOGY("Биология"),
    GEOGRAPHY("География"),
    HISTORY("История"),
    SOCIAL_SCIENCE("Обществознание"),
    LANGUAGE("Русский язык и литература"),
    FOREIGN_LANGUAGE("Иностранные языки"),
    LITERATURE("Художественная литература"),
    TECHNOLOGY("Технология"),
    ARTS("Искусство"),
    SPORTS("Физическая культура"),
    TEXTBOOK("Учебники и учебные пособия");

    private final String displayName;

    CatalogSection(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
