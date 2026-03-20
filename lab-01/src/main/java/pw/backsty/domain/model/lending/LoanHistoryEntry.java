package pw.backsty.domain.model.lending;

import java.time.LocalDateTime;

/**
 * Одна запись в формуляре читателя.
 * Фиксирует момент времени, новый статус абонемента и текстовое примечание.
 *
 * <p>Используется как элемент истории внутри {@link Loan}.
 *
 * @param timestamp момент фиксации события
 * @param status    статус абонемента на момент события
 * @param note      текстовое описание события (например, «Выдача», «Возврат с просрочкой»)
 */
public record LoanHistoryEntry(
        LocalDateTime timestamp,
        LoanStatus    status,
        String        note
) {}
