package ua.kpi.comsys.vthreads;

import java.time.LocalDate;

public class SearchQueryValidator {

    public static void validate(SearchQuery query) {
        if (query == null) {
            throw new IllegalArgumentException("Запит не може бути порожнім");
        }

        if (query.origin() == null ||
                !query.origin().matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Некоректний код аеропорту відправлення");
        }

        if (query.destination() == null ||
                !query.destination().matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Некоректний код аеропорту призначення");
        }

        if (query.origin().equals(query.destination())) {
            throw new IllegalArgumentException(
                    "Аеропорти відправлення та призначення повинні відрізнятися");
        }

        LocalDate today = LocalDate.now();

        if (query.date() == null ||
                query.date().isBefore(today) ||
                query.date().isAfter(today.plusYears(1))) {
            throw new IllegalArgumentException("Некоректна дата подорожі");
        }
    }
}