package pw.backsty.application.service;

import pw.backsty.domain.model.lending.Loan;

/**
 * Интерфейс сервиса уведомлений о просрочках.
 *
 * <p>
 * Реализация:
 * {@link pw.backsty.infrastructure.notification.ConsoleNotificationService}.
 *
 */
public interface NotificationService {

    /**
     * Отправить уведомление читателю о просрочке возврата книги.
     *
     * @param loan просроченный абонемент
     */
    void sendOverdueNotification(Loan loan);
}
