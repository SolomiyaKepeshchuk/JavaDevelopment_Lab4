package ua.kpi.comsys.vthreads;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SearchQueryValidatorTest {

    @Test
    void validQueryTest() {
        SearchQuery query = new SearchQuery(
                "KBP", "LHR", LocalDate.now().plusDays(10));

        assertDoesNotThrow(() -> SearchQueryValidator.validate(query));
    }

    @Test
    void nullQueryTest() {
        assertThrows(IllegalArgumentException.class,
                () -> SearchQueryValidator.validate(null));
    }

    @Test
    void invalidOriginTest() {
        SearchQuery query = new SearchQuery(
                "kbp", "LHR", LocalDate.now().plusDays(10));

        assertThrows(IllegalArgumentException.class,
                () -> SearchQueryValidator.validate(query));
    }

    @Test
    void invalidDestinationTest() {
        SearchQuery query = new SearchQuery(
                "KBP", "LH", LocalDate.now().plusDays(10));

        assertThrows(IllegalArgumentException.class,
                () -> SearchQueryValidator.validate(query));
    }

    @Test
    void sameAirportsTest() {
        SearchQuery query = new SearchQuery(
                "KBP", "KBP", LocalDate.now().plusDays(10));

        assertThrows(IllegalArgumentException.class,
                () -> SearchQueryValidator.validate(query));
    }

    @Test
    void pastDateTest() {
        SearchQuery query = new SearchQuery(
                "KBP", "LHR", LocalDate.now().minusDays(1));

        assertThrows(IllegalArgumentException.class,
                () -> SearchQueryValidator.validate(query));
    }

    @Test
    void dateAfterOneYearTest() {
        SearchQuery query = new SearchQuery(
                "KBP", "LHR", LocalDate.now().plusYears(1).plusDays(1));

        assertThrows(IllegalArgumentException.class,
                () -> SearchQueryValidator.validate(query));
    }

    @Test
    void nullDateTest() {
        SearchQuery query = new SearchQuery("KBP", "LHR", null);

        assertThrows(IllegalArgumentException.class,
                () -> SearchQueryValidator.validate(query));
    }

    @Test
    void validBoundaryDatesTest() {
        SearchQuery first = new SearchQuery(
                "KBP", "LHR", LocalDate.now());

        SearchQuery second = new SearchQuery(
                "KBP", "LHR", LocalDate.now().plusYears(1));

        assertDoesNotThrow(() -> SearchQueryValidator.validate(first));
        assertDoesNotThrow(() -> SearchQueryValidator.validate(second));
    }
}