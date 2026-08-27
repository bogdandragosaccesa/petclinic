package victor.training.petclinic.domain;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The rule itself, in isolation. Both write paths (REST {@code VisitRestController} and MCP {@code PetClinicMcp})
 * delegate here, so this is where the boundaries are pinned down: [today, today + 1 year], both ends inclusive.
 */
class VisitDatePolicyTest {

    @Test
    void rejectsYesterday() {
        assertThatThrownBy(() -> VisitDatePolicy.requireBookable(LocalDate.now().minusDays(1)))
                .isInstanceOf(InvalidVisitDateException.class)
                .hasMessageContaining("must be today or in the future");
    }

    @Test
    void acceptsToday() {
        assertThatCode(() -> VisitDatePolicy.requireBookable(LocalDate.now())).doesNotThrowAnyException();
    }

    @Test
    void acceptsTomorrow() {
        assertThatCode(() -> VisitDatePolicy.requireBookable(LocalDate.now().plusDays(1))).doesNotThrowAnyException();
    }

    @Test
    void acceptsExactlyOneYearAhead() {
        assertThatCode(() -> VisitDatePolicy.requireBookable(LocalDate.now().plusYears(1))).doesNotThrowAnyException();
    }

    @Test
    void rejectsMoreThanOneYearAhead() {
        assertThatThrownBy(() -> VisitDatePolicy.requireBookable(LocalDate.now().plusYears(1).plusDays(1)))
                .isInstanceOf(InvalidVisitDateException.class)
                .hasMessageContaining("more than 1 year in the future");
    }

    @Test
    void treatsANullDateAsNothingToCheck() {
        assertThatCode(() -> VisitDatePolicy.requireBookable(null)).doesNotThrowAnyException();
        assertThatCode(() -> VisitDatePolicy.requireNotInThePast(null)).doesNotThrowAnyException();
    }

    @Test
    void requireNotInThePastOnlyGuardsTheLowerBound() {
        assertThatThrownBy(() -> VisitDatePolicy.requireNotInThePast(LocalDate.now().minusDays(1)))
                .isInstanceOf(InvalidVisitDateException.class);
        // far-future dates identify existing visits (e.g. cancellation), so the horizon does not apply here
        assertThatCode(() -> VisitDatePolicy.requireNotInThePast(LocalDate.now().plusYears(5)))
                .doesNotThrowAnyException();
    }

    @Test
    void exposesItsInclusiveBounds() {
        assertThat(VisitDatePolicy.earliestBookableDate()).isEqualTo(LocalDate.now());
        assertThat(VisitDatePolicy.latestBookableDate()).isEqualTo(LocalDate.now().plusYears(1));
    }

    @Test
    void isReportedAsABadArgumentSoTheMcpToolPathKeepsItsContract() {
        assertThat(new InvalidVisitDateException("x")).isInstanceOf(IllegalArgumentException.class);
    }
}
