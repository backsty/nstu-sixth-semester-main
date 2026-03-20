package pw.backsty.infrastructure.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pw.backsty.application.service.NotificationService;
import pw.backsty.domain.model.lending.Loan;

/**
 * Реализация {@link NotificationService} через вывод в лог.
 *
 * <p>
 * В рамках лабораторной работы уведомления выводятся в консоль
 * через SLF4J/Logback. В реальной системе здесь был бы email или SMS.
 */
public class ConsoleNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(ConsoleNotificationService.class);

    @Override
    public void sendOverdueNotification(Loan loan) {
        String borrower = loan.getBorrower().getFullName();
        String title = loan.getBookCopy().getBook().getTitle();
        String dueDate = loan.getDueDate().toString();
        long days = loan.getOverdueDays();

        log.warn("ПРОСРОЧКА | Читатель: {} | Книга: «{}» | Срок был: {} | Просрочено дней: {}",
                borrower, title, dueDate, days);
    }
}
