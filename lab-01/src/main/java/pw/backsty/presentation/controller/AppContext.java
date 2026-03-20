package pw.backsty.presentation.controller;

import pw.backsty.application.service.LendingService;
import pw.backsty.application.service.NotificationService;
import pw.backsty.application.service.QrCodeService;
import pw.backsty.domain.repository.BookRepository;
import pw.backsty.domain.repository.LibraryCardRepository;
import pw.backsty.domain.repository.LoanRepository;
import pw.backsty.domain.repository.PersonRepository;
import pw.backsty.infrastructure.notification.ConsoleNotificationService;
import pw.backsty.infrastructure.persistence.InMemoryBookRepository;
import pw.backsty.infrastructure.persistence.InMemoryLibraryCardRepository;
import pw.backsty.infrastructure.persistence.InMemoryLoanRepository;
import pw.backsty.infrastructure.persistence.InMemoryPersonRepository;
import pw.backsty.infrastructure.qr.ZxingQrCodeGenerator;

/**
 * Контейнер сервисов приложения (Service Locator).
 *
 * <p>
 * Создаёт и хранит единственный экземпляр каждого сервиса
 * и репозитория. Используется FXML-контроллерами, которые
 * не могут получить зависимости через конструктор.
 *
 * <p>
 * Инициализируется один раз в {@link pw.backsty.App}
 * до открытия главного окна.
 */
public final class AppContext {

    private static AppContext instance;

    // ── Репозитории ───────────────────────────────────────────────────────────
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final LibraryCardRepository cardRepository;
    private final PersonRepository personRepository;

    // ── Сервисы ───────────────────────────────────────────────────────────────
    private final QrCodeService qrCodeService;
    private final NotificationService notificationService;
    private final LendingService lendingService;

    // ── Конструктор ───────────────────────────────────────────────────────────

    private AppContext() {
        // Репозитории
        bookRepository = new InMemoryBookRepository();
        loanRepository = new InMemoryLoanRepository();
        cardRepository = new InMemoryLibraryCardRepository();
        personRepository = new InMemoryPersonRepository();

        // Сервисы
        qrCodeService = new QrCodeService(new ZxingQrCodeGenerator());
        notificationService = new ConsoleNotificationService();
        lendingService = new LendingService(
                loanRepository, cardRepository, notificationService);
    }

    // ── Singleton ─────────────────────────────────────────────────────────────

    public static AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public BookRepository getBookRepository() {
        return bookRepository;
    }

    public LoanRepository getLoanRepository() {
        return loanRepository;
    }

    public LibraryCardRepository getCardRepository() {
        return cardRepository;
    }

    public PersonRepository getPersonRepository() {
        return personRepository;
    }

    public QrCodeService getQrCodeService() {
        return qrCodeService;
    }

    public LendingService getLendingService() {
        return lendingService;
    }
}
