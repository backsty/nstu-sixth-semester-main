package pw.backsty;

import java.time.LocalDate;
import java.util.function.Consumer;

import pw.backsty.domain.model.book.Book;
import pw.backsty.domain.model.book.BookCopy;
import pw.backsty.domain.model.book.BookCopyStatus;
import pw.backsty.domain.model.book.CatalogSection;
import pw.backsty.domain.model.education.SchoolClass;
import pw.backsty.domain.model.education.Subject;
import pw.backsty.domain.model.lending.LibraryCard;
import pw.backsty.domain.model.lending.LibraryCardStatus;
import pw.backsty.domain.model.lending.Loan;
import pw.backsty.domain.model.person.ExternalPerson;
import pw.backsty.domain.model.person.Librarian;
import pw.backsty.domain.model.person.Student;
import pw.backsty.domain.model.person.Teacher;
import pw.backsty.presentation.controller.AppContext;

/**
 * Инициализатор демонстрационных данных с поддержкой прогресса.
 *
 * <p>Покрывает все сценарии для полного тестирования:
 * <ul>
 *   <li>Книги всех основных разделов каталога, в т.ч. полностью выданные</li>
 *   <li>Читатели: ученики разных классов, учителя, внешнее лицо</li>
 *   <li>Активные выдачи (разные сроки)</li>
 *   <li>Просроченные выдачи (разные дни просрочки)</li>
 *   <li>Возвращённые выдачи (в срок и с просрочкой)</li>
 *   <li>Утерянная книга</li>
 *   <li>Продлённый абонемент</li>
 *   <li>Читатель у лимита выдач (4 из 5)</li>
 *   <li>Читатель с заблокированным билетом</li>
 *   <li>Читатель с истёкшим билетом</li>
 *   <li>Аннулированный билет</li>
 *   <li>Экземпляр в ремонте и списанный экземпляр</li>
 *   <li>Книга без экземпляров</li>
 *   <li>Читательский билет без единой выдачи</li>
 * </ul>
 */
public class DataInitializer {

    private final AppContext ctx = AppContext.getInstance();
    private Consumer<String> statusListener;
    private Consumer<Double> progressListener;

    public void setStatusListener(Consumer<String> listener)  { this.statusListener  = listener; }
    public void setProgressListener(Consumer<Double> listener) { this.progressListener = listener; }

    private void updateStatus(String status)    { if (statusListener  != null) statusListener.accept(status); }
    private void updateProgress(double progress) { if (progressListener != null) progressListener.accept(progress); }

    private void step(int current, int total) {
        updateProgress(current / (double) total);
        try { Thread.sleep(60); } catch (InterruptedException ignored) {}
    }

    // ═════════════════════════════════════════════════════════════════════════
    public void init() {
        final int TOTAL = 18;
        int s = 0;

        // ── 1. Персонал ───────────────────────────────────────────────────────
        updateStatus("Загрузка персонала...");
        Librarian librarian = new Librarian("Мария", "Сидорова", "admin");
        librarian.setPatronymic("Ивановна");
        librarian.setAdmin(true);
        librarian.setPhone("+7 (383) 000-00-00");
        ctx.getPersonRepository().save(librarian);

        Librarian librarianJunior = new Librarian("Татьяна", "Громова", "tanya");
        librarianJunior.setPatronymic("Юрьевна");
        librarianJunior.setAdmin(false);
        librarianJunior.setPhone("+7 (383) 000-00-01");
        ctx.getPersonRepository().save(librarianJunior);
        step(++s, TOTAL);

        // ── 2. Классы ─────────────────────────────────────────────────────────
        updateStatus("Загрузка классов...");
        SchoolClass class6A  = new SchoolClass(6,  "А");
        SchoolClass class7V  = new SchoolClass(7,  "В");
        SchoolClass class8A  = new SchoolClass(8,  "А");
        SchoolClass class8B  = new SchoolClass(8,  "Б");
        SchoolClass class9B  = new SchoolClass(9,  "Б");
        SchoolClass class10A = new SchoolClass(10, "А");
        SchoolClass class11A = new SchoolClass(11, "А");
        step(++s, TOTAL);

        // ── 3. Предметы ───────────────────────────────────────────────────────
        updateStatus("Загрузка предметов...");
        Subject math      = new Subject("Математика");
        Subject physics   = new Subject("Физика");
        Subject russian   = new Subject("Русский язык");
        Subject history   = new Subject("История");
        Subject biology   = new Subject("Биология");
        Subject chemistry = new Subject("Химия");
        step(++s, TOTAL);

        // ── 4. Учителя ────────────────────────────────────────────────────────
        updateStatus("Загрузка учителей...");
        Teacher t1 = new Teacher("Андрей", "Петров");
        t1.setPatronymic("Сергеевич");
        t1.addSubject(math); t1.addSubject(physics);
        class8A.setClassTeacher(t1); class9B.setClassTeacher(t1);
        ctx.getPersonRepository().save(t1);

        Teacher t2 = new Teacher("Елена", "Козлова");
        t2.setPatronymic("Николаевна");
        t2.addSubject(russian); t2.addSubject(history);
        class11A.setClassTeacher(t2); class10A.setClassTeacher(t2);
        ctx.getPersonRepository().save(t2);

        Teacher t3 = new Teacher("Ирина", "Воронова");
        t3.setPatronymic("Павловна");
        t3.addSubject(biology); t3.addSubject(chemistry);
        class7V.setClassTeacher(t3); class8B.setClassTeacher(t3); class6A.setClassTeacher(t3);
        ctx.getPersonRepository().save(t3);
        step(++s, TOTAL);

        // ── 5. Ученики ────────────────────────────────────────────────────────
        updateStatus("Загрузка учеников...");
        // 8А
        Student ivan    = newStudent("Иван",    "Иванов",    "Александрович", class8A,  2022);
        Student anna    = newStudent("Анна",    "Смирнова",  "Дмитриевна",    class8A,  2022);
        // 8Б
        Student nikita  = newStudent("Никита",  "Зайцев",    "Олегович",      class8B,  2022);
        Student sofia   = newStudent("София",   "Белова",    "Ивановна",      class8B,  2022);
        // 9Б
        Student dmitry  = newStudent("Дмитрий", "Попов",     "Олегович",      class9B,  2021);
        Student olga    = newStudent("Ольга",   "Новикова",  "Андреевна",     class9B,  2021);
        // 10А
        Student pavel   = newStudent("Павел",   "Орлов",     "Михайлович",    class10A, 2020);
        Student marina  = newStudent("Марина",  "Фёдорова",  "Сергеевна",     class10A, 2020);
        // 11А
        Student alexei  = newStudent("Алексей", "Соколов",   "Викторович",    class11A, 2019);
        Student diana   = newStudent("Диана",   "Лебедева",  "Романовна",     class11A, 2019);
        // 7В
        Student misha   = newStudent("Михаил",  "Кузнецов",  "Петрович",      class7V,  2023);
        // 6А — новые читатели
        Student katya   = newStudent("Екатерина","Морозова", "Олеговна",      class6A,  2024);
        Student senya   = newStudent("Семён",   "Степанов",  "Игоревич",      class6A,  2024);

        // Внешнее лицо — родитель (для теста ExternalPerson)
        ExternalPerson parent = new ExternalPerson("Сергей", "Иванов");
        parent.setPatronymic("Петрович");
        parent.setOrganisation("Родитель ученика");
        parent.setPhone("+7 (913) 123-45-67");
        ctx.getPersonRepository().save(parent);
        step(++s, TOTAL);

        // ── 6. Художественная литература ──────────────────────────────────────
        updateStatus("Загрузка художественных книг...");
        Book master   = newBook("978-5-17-090311-5", "Мастер и Маргарита",       "Булгаков М.А.",    "АСТ",            2020, CatalogSection.LITERATURE);
        Book voyna    = newBook("978-5-17-090255-2", "Война и мир",              "Толстой Л.Н.",     "АСТ",            2015, CatalogSection.LITERATURE);
        Book prestup  = newBook("978-5-04-116622-5", "Преступление и наказание", "Достоевский Ф.М.", "Эксмо",          2020, CatalogSection.LITERATURE);
        Book revizor  = newBook("978-5-08-005553-4", "Ревизор",                  "Гоголь Н.В.",      "Детская лит-ра", 2018, CatalogSection.LITERATURE);
        Book onegin   = newBook("978-5-17-099012-2", "Евгений Онегин",           "Пушкин А.С.",      "АСТ",            2021, CatalogSection.LITERATURE);
        Book oblomov  = newBook("978-5-04-121033-9", "Обломов",                  "Гончаров И.А.",    "Эксмо",          2019, CatalogSection.LITERATURE);
        // Книга БЕЗ экземпляров — для теста пустого фонда
        newBook("978-5-17-000001-1", "Мёртвые души", "Гоголь Н.В.", "АСТ", 2020, CatalogSection.LITERATURE);
        step(++s, TOTAL);

        // ── 7. Учебники математика/физика ─────────────────────────────────────
        updateStatus("Загрузка учебников (точные науки)...");
        Book algebra8  = newTextbook("978-5-09-038413-7", "Алгебра. 8 класс",      "Макарычев Ю.Н.",  "Просвещение", 2022, "Математика",  8);
        Book algebra9  = newTextbook("978-5-09-038414-4", "Алгебра. 9 класс",      "Макарычев Ю.Н.",  "Просвещение", 2022, "Математика",  9);
        Book algebra10 = newTextbook("978-5-09-038415-1", "Алгебра. 10–11 класс",  "Колмогоров А.Н.", "Просвещение", 2023, "Математика", 10);
        Book geom8     = newTextbook("978-5-09-036530-3", "Геометрия. 8–9 класс",  "Атанасян Л.С.",   "Просвещение", 2021, "Математика",  8);
        Book physics8  = newTextbook("978-5-09-059019-7", "Физика. 8 класс",       "Перышкин А.В.",   "Дрофа",       2023, "Физика",      8);
        Book physics9  = newTextbook("978-5-09-059020-3", "Физика. 9 класс",       "Перышкин А.В.",   "Дрофа",       2023, "Физика",      9);
        Book physics10 = newTextbook("978-5-09-059021-0", "Физика. 10 класс",      "Мякишев Г.Я.",    "Просвещение", 2022, "Физика",     10);
        step(++s, TOTAL);

        // ── 8. Учебники гуманитарные ──────────────────────────────────────────
        updateStatus("Загрузка учебников (гуманитарные)...");
        Book history8   = newTextbook("978-5-09-078932-1", "История России. 8 класс",   "Арсентьев Н.М.",   "Просвещение", 2023, "История",       8);
        Book history10  = newTextbook("978-5-09-089112-5", "История. 10 класс",         "Горинов М.М.",     "Просвещение", 2022, "История",      10);
        Book history11  = newTextbook("978-5-09-078933-8", "История. 11 класс",         "Волобуев О.В.",    "Просвещение", 2022, "История",      11);
        Book russian9   = newTextbook("978-5-09-104023-0", "Русский язык. 9 класс",     "Тростенцова Л.А.","Просвещение", 2023, "Русский язык",  9);
        Book russian10  = newTextbook("978-5-09-104024-7", "Русский язык. 10–11 класс", "Гольцова Н.Г.",   "Просвещение", 2023, "Русский язык", 10);
        Book biology9   = newTextbook("978-5-09-067011-3", "Биология. 9 класс",         "Пасечник В.В.",   "Просвещение", 2022, "Биология",      9);
        Book chemistry8 = newTextbook("978-5-09-071244-2", "Химия. 8 класс",            "Рудзитис Г.Е.",   "Просвещение", 2022, "Химия",         8);
        step(++s, TOTAL);

        // ── 9. Справочники и прочее ───────────────────────────────────────────
        updateStatus("Загрузка справочников...");
        Book encykl  = newBook("978-5-353-08930-4", "Большая детская энциклопедия",   "Коллектив авторов", "РОСМЭН", 2019, CatalogSection.GENERAL);
        Book dict    = newBook("978-5-17-100045-6", "Толковый словарь русского языка", "Ожегов С.И.",       "АСТ",    2021, CatalogSection.LANGUAGE);
        Book atlas   = newBook("978-5-17-111222-3", "Географический атлас России",    "Коллектив авторов", "АСТ",    2022, CatalogSection.GEOGRAPHY);
        step(++s, TOTAL);

        // ── 10. Экземпляры ────────────────────────────────────────────────────
        updateStatus("Регистрация экземпляров...");
        addCopies(algebra8,   "А8-001", "А8-002", "А8-003", "А8-004", "А8-005");
        addCopies(algebra9,   "А9-001", "А9-002", "А9-003");
        addCopies(algebra10,  "А10-001", "А10-002");
        addCopies(geom8,      "Г8-001", "Г8-002", "Г8-003", "Г8-004");
        addCopies(physics8,   "Ф8-001", "Ф8-002", "Ф8-003");
        addCopies(physics9,   "Ф9-001", "Ф9-002");
        addCopies(physics10,  "Ф10-001", "Ф10-002", "Ф10-003");
        addCopies(history8,   "И8-001", "И8-002", "И8-003");
        addCopies(history10,  "И10-001", "И10-002");
        addCopies(history11,  "И11-001", "И11-002");
        addCopies(russian9,   "Р9-001", "Р9-002");
        addCopies(russian10,  "Р10-001", "Р10-002");
        addCopies(biology9,   "Б9-001", "Б9-002");
        addCopies(chemistry8, "Хим8-001", "Хим8-002");
        addCopies(master,     "Х-001", "Х-002", "Х-003");
        addCopies(voyna,      "Х-004", "Х-005", "Х-006");
        addCopies(prestup,    "Х-007", "Х-008");
        addCopies(revizor,    "Х-009");
        addCopies(onegin,     "Х-010", "Х-011");
        addCopies(oblomov,    "Х-012");
        addCopies(encykl,     "Э-001", "Э-002");
        addCopies(dict,       "С-001");
        addCopies(atlas,      "Атл-001", "Атл-002");
        step(++s, TOTAL);

        // ── 11. Читательские билеты ───────────────────────────────────────────
        updateStatus("Оформление читательских билетов...");
        LibraryCard cardIvan   = issueCard(ivan,   "001");
        LibraryCard cardAnna   = issueCard(anna,   "002");
        LibraryCard cardDmitry = issueCard(dmitry, "003");
        LibraryCard cardOlga   = issueCard(olga,   "004");
        LibraryCard cardAlexei = issueCard(alexei, "005");
        LibraryCard cardPavel  = issueCard(pavel,  "006");
        LibraryCard cardMarina = issueCard(marina, "007");
        LibraryCard cardDiana  = issueCard(diana,  "008");
        LibraryCard cardNikita = issueCard(nikita, "009");
        LibraryCard cardSofia  = issueCard(sofia,  "010");
        LibraryCard cardMisha  = issueCard(misha,  "011");
        LibraryCard cardKatya  = issueCard(katya,  "012");
        // Семёнов — билет есть, выдач не будет (тест «новый читатель без истории»)
        issueCard(senya,  "013");
        // Билет для внешнего посетителя
        LibraryCard cardParent = ctx.getLendingService().issueLibraryCard(parent, "014");
        tryGenerateCardQr(cardParent);
        step(++s, TOTAL);

        // ── 12. Активные выдачи (в срок) ─────────────────────────────────────
        updateStatus("Создание активных выдач...");
        // Иванов — Алгебра 8 кл. (14 дней)
        ctx.getLendingService().issueCopy(algebra8.getCopies().get(0), cardIvan, 14);
        // Попов — Война и мир (21 день)
        ctx.getLendingService().issueCopy(voyna.getCopies().get(0), cardDmitry, 21);
        // Соколов — История 11 кл. (14 дней)
        ctx.getLendingService().issueCopy(history11.getCopies().get(0), cardAlexei, 14);
        // Орлов — Физика 10 кл. (10 дней)
        ctx.getLendingService().issueCopy(physics10.getCopies().get(0), cardPavel, 10);
        // Фёдорова — Алгебра 10 кл. (14 дней)
        ctx.getLendingService().issueCopy(algebra10.getCopies().get(0), cardMarina, 14);
        // Лебедева — Русский 10–11 кл. (7 дней)
        ctx.getLendingService().issueCopy(russian10.getCopies().get(0), cardDiana, 7);
        // Зайцев — Мастер и Маргарита (30 дней)
        ctx.getLendingService().issueCopy(master.getCopies().get(0), cardNikita, 30);
        // Белова — Химия 8 кл. (14 дней)
        ctx.getLendingService().issueCopy(chemistry8.getCopies().get(0), cardSofia, 14);
        // Кузнецов — Атлас (7 дней)
        ctx.getLendingService().issueCopy(atlas.getCopies().get(0), cardMisha, 7);
        // Морозова — Биология 9 кл. (14 дней) — активная, близко к сроку (2 дня)
        Loan loanKatyaActive = ctx.getLendingService().issueCopy(biology9.getCopies().get(0), cardKatya, 14);
        loanKatyaActive.setDueDate(LocalDate.now().plusDays(2));
        ctx.getLoanRepository().save(loanKatyaActive);
        // Родитель — Энциклопедия (14 дней)
        ctx.getLendingService().issueCopy(encykl.getCopies().get(0), cardParent, 14);
        step(++s, TOTAL);

        // ── 13. Продлённые абонементы ─────────────────────────────────────────
        updateStatus("Создание продлённых абонементов...");
        // Попов берёт ещё Преступление и наказание, затем продлевает
        Loan loanDmitryExtended = ctx.getLendingService().issueCopy(prestup.getCopies().get(0), cardDmitry, 14);
        ctx.getLendingService().extendLoan(loanDmitryExtended, 14);   // продление +14 дней
        // Орлов — берёт Геометрию и продлевает дважды
        Loan loanPavelExtended = ctx.getLendingService().issueCopy(geom8.getCopies().get(0), cardPavel, 14);
        ctx.getLendingService().extendLoan(loanPavelExtended, 7);
        ctx.getLendingService().extendLoan(loanPavelExtended, 7);
        step(++s, TOTAL);

        // ── 14. Просроченные выдачи ───────────────────────────────────────────
        updateStatus("Создание просроченных выдач...");
        // Смирнова — Физика 8 кл. просрочена на 5 дней
        Loan loanAnnaOverdue = ctx.getLendingService().issueCopy(physics8.getCopies().get(0), cardAnna, 14);
        loanAnnaOverdue.setDueDate(LocalDate.now().minusDays(5));
        loanAnnaOverdue.markOverdue();
        ctx.getLoanRepository().save(loanAnnaOverdue);

        // Зайцев — История 8 кл. просрочена на 10 дней
        Loan loanNikitaOverdue = ctx.getLendingService().issueCopy(history8.getCopies().get(0), cardNikita, 14);
        loanNikitaOverdue.setDueDate(LocalDate.now().minusDays(10));
        loanNikitaOverdue.markOverdue();
        ctx.getLoanRepository().save(loanNikitaOverdue);

        // Попов — Алгебра 9 кл. просрочена на 30 дней (долгая просрочка)
        Loan loanDmitryOverdue = ctx.getLendingService().issueCopy(algebra9.getCopies().get(0), cardDmitry, 14);
        loanDmitryOverdue.setDueDate(LocalDate.now().minusDays(30));
        loanDmitryOverdue.markOverdue();
        ctx.getLoanRepository().save(loanDmitryOverdue);

        // Соколов — Алгебра 8 кл. просрочена на 2 дня
        Loan loanAlexeiOverdue = ctx.getLendingService().issueCopy(algebra8.getCopies().get(1), cardAlexei, 14);
        loanAlexeiOverdue.setDueDate(LocalDate.now().minusDays(2));
        loanAlexeiOverdue.markOverdue();
        ctx.getLoanRepository().save(loanAlexeiOverdue);
        step(++s, TOTAL);

        // ── 15. Возвращённые выдачи ───────────────────────────────────────────
        updateStatus("Создание возвратов...");
        // Новикова — Геометрия возвращена 3 дня назад (в срок)
        Loan loanOlgaRet1 = ctx.getLendingService().issueCopy(geom8.getCopies().get(1), cardOlga, 14);
        loanOlgaRet1.returnBook(LocalDate.now().minusDays(3));
        geom8.getCopies().get(1).setStatus(BookCopyStatus.AVAILABLE);
        ctx.getLoanRepository().save(loanOlgaRet1);
        ctx.getCardRepository().save(cardOlga);

        // Новикова — Физика 9 кл. возвращена месяц назад (в срок)
        Loan loanOlgaRet2 = ctx.getLendingService().issueCopy(physics9.getCopies().get(0), cardOlga, 14);
        loanOlgaRet2.returnBook(LocalDate.now().minusDays(30));
        physics9.getCopies().get(0).setStatus(BookCopyStatus.AVAILABLE);
        ctx.getLoanRepository().save(loanOlgaRet2);
        ctx.getCardRepository().save(cardOlga);

        // Лебедева — Евгений Онегин возвращён неделю назад (просрочка 3 дня)
        Loan loanDianaRet = ctx.getLendingService().issueCopy(onegin.getCopies().get(0), cardDiana, 14);
        loanDianaRet.setDueDate(LocalDate.now().minusDays(10));   // срок истёк 10 дней назад
        loanDianaRet.returnBook(LocalDate.now().minusDays(7));    // вернули через 3 дня просрочки
        onegin.getCopies().get(0).setStatus(BookCopyStatus.AVAILABLE);
        ctx.getLoanRepository().save(loanDianaRet);
        ctx.getCardRepository().save(cardDiana);

        // Фёдорова — История 10 (старая выдача, возвращена давно)
        Loan loanMarinaRet = ctx.getLendingService().issueCopy(history10.getCopies().get(0), cardMarina, 14);
        loanMarinaRet.setDueDate(LocalDate.now().minusDays(60));
        loanMarinaRet.returnBook(LocalDate.now().minusDays(65));  // вернула досрочно
        history10.getCopies().get(0).setStatus(BookCopyStatus.AVAILABLE);
        ctx.getLoanRepository().save(loanMarinaRet);
        ctx.getCardRepository().save(cardMarina);
        step(++s, TOTAL);

        // ── 16. Особые случаи с экземплярами ─────────────────────────────────
        updateStatus("Регистрация особых случаев...");
        // Мастер и Маргарита — третий экземпляр утерян читателем (markLost)
        Loan loanLost = ctx.getLendingService().issueCopy(master.getCopies().get(2), cardMisha, 14);
        loanLost.markLost();
        master.getCopies().get(2).setStatus(BookCopyStatus.WRITTEN_OFF);
        ctx.getLoanRepository().save(loanLost);
        ctx.getLoanRepository().save(loanLost);
        ctx.getBookRepository().save(master);

        // Обломов — единственный экземпляр в ремонте
        oblomov.getCopies().get(0).setStatus(BookCopyStatus.REPAIR);
        ctx.getBookRepository().save(oblomov);

        // Война и мир — второй экземпляр зарезервирован
        voyna.getCopies().get(1).setStatus(BookCopyStatus.RESERVED);
        ctx.getBookRepository().save(voyna);

        // Словарь — единственный экземпляр списан
        dict.getCopies().get(0).setStatus(BookCopyStatus.WRITTEN_OFF);
        ctx.getBookRepository().save(dict);
        step(++s, TOTAL);

        // ── 17. Особые статусы билетов ────────────────────────────────────────
        updateStatus("Настройка статусов билетов...");
        // Смирнова — билет заблокирован (просроченные книги не возвращены)
        cardAnna.setStatus(LibraryCardStatus.BLOCKED);
        ctx.getCardRepository().save(cardAnna);

        // Кузнецов — билет заблокирован (выдана + утеряна книга)
        cardMisha.setStatus(LibraryCardStatus.BLOCKED);
        ctx.getCardRepository().save(cardMisha);

        // Попов — билет заблокирован (длительная просрочка)
        cardDmitry.setStatus(LibraryCardStatus.BLOCKED);
        ctx.getCardRepository().save(cardDmitry);

        // Белова — билет истёк (expiry в прошлом, статус EXPIRED)
        cardSofia.setExpiryDate(LocalDate.now().minusDays(30));
        cardSofia.setStatus(LibraryCardStatus.EXPIRED);
        ctx.getCardRepository().save(cardSofia);

        // Морозова — билет истёк, но будет продлён (тест renewLibraryCard)
        cardKatya.setExpiryDate(LocalDate.now().minusDays(10));
        cardKatya.setStatus(LibraryCardStatus.EXPIRED);
        ctx.getLendingService().renewLibraryCard(cardKatya); // продление → ACTIVE

        // Родитель — билет аннулирован (читатель выбыл; сначала нужно вернуть книгу)
        Loan parentLoan = cardParent.getLoanHistory().stream()
                .filter(l -> l.getStatus() == pw.backsty.domain.model.lending.LoanStatus.ACTIVE)
                .findFirst().orElse(null);
        if (parentLoan != null) {
            parentLoan.returnBook(LocalDate.now());
            parentLoan.getBookCopy().setStatus(BookCopyStatus.AVAILABLE);
            ctx.getLoanRepository().save(parentLoan);
        }
        cardParent.setStatus(LibraryCardStatus.CANCELLED);
        ctx.getCardRepository().save(cardParent);
        step(++s, TOTAL);

        // ── 18. Читатель у лимита выдач (4 из 5) ─────────────────────────────
        updateStatus("Тест лимита выдач...");
        // Иванов уже имеет 1 выдачу, добавим ещё 3 → итого 4 (лимит 5)
        ctx.getLendingService().issueCopy(algebra8.getCopies().get(2), cardIvan, 14);
        ctx.getLendingService().issueCopy(algebra8.getCopies().get(3), cardIvan, 14);
        ctx.getLendingService().issueCopy(geom8.getCopies().get(2),    cardIvan, 14);
        // cardIvan теперь имеет 4 активных выдачи — можно выдать ещё 1, но не 2
        step(++s, TOTAL);

        updateStatus("Готово!");
        updateProgress(1.0);
    }

    // ═════════════════════════════════════════════════════════════════════════
    // Вспомогательные методы
    // ═════════════════════════════════════════════════════════════════════════

    private LibraryCard issueCard(Student student, String number) {
        LibraryCard card = ctx.getLendingService().issueLibraryCard(student, number);
        tryGenerateCardQr(card);
        return card;
    }

    private Student newStudent(String first, String last, String patronymic,
                               SchoolClass cls, int admissionYear) {
        Student s = new Student(first, last, cls);
        s.setPatronymic(patronymic);
        s.setAdmissionYear(admissionYear);
        cls.addStudent(s);
        ctx.getPersonRepository().save(s);
        return s;
    }

    private Book newBook(String isbn, String title, String author,
                         String publisher, int year, CatalogSection section) {
        Book b = new Book(isbn, title, author);
        b.setPublisher(publisher);
        b.setPublishYear(year);
        b.setSection(section);
        ctx.getBookRepository().save(b);
        return b;
    }

    private Book newTextbook(String isbn, String title, String author,
                             String publisher, int year,
                             String subject, int gradeLevel) {
        Book b = newBook(isbn, title, author, publisher, year, CatalogSection.TEXTBOOK);
        b.setSubject(subject);
        b.setGradeLevel(gradeLevel);
        return b;
    }

    private void addCopies(Book book, String... inventoryNumbers) {
        for (String inv : inventoryNumbers) {
            book.addCopy(new BookCopy(inv, book));
        }
        ctx.getBookRepository().save(book);
    }

    private void tryGenerateCardQr(LibraryCard card) {
        try {
            ctx.getQrCodeService().generateForLibraryCard(card);
            ctx.getCardRepository().save(card);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(DataInitializer.class)
                    .warn("Не удалось сгенерировать QR для билета №{}: {}",
                            card.getCardNumber(), e.getMessage());
        }
    }
}
