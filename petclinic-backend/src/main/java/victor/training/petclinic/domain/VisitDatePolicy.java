package victor.training.petclinic.domain;

import java.time.LocalDate;
import java.time.Period;

/**
 * The single source of truth for when a visit may be scheduled.
 * <p>
 * A visit is an <em>appointment</em>, not a historical record: it may never be dated in the past, and it may not be
 * booked further than {@link #BOOKING_HORIZON} ahead. Both write paths — {@code rest.VisitRestController} and
 * {@code mcp.PetClinicMcp} — call this class, so the web UI and the chatbot cannot drift apart again (they did:
 * REST used to accept any date on or after the pet's birth date while MCP already refused past dates).
 * <p>
 * All bounds are inclusive: today is bookable, and so is exactly {@code today + BOOKING_HORIZON}.
 */
public final class VisitDatePolicy {

    /** How far ahead a visit may be booked. */
    public static final Period BOOKING_HORIZON = Period.ofYears(1);

    private VisitDatePolicy() {
    }

    /** Earliest bookable date, inclusive: today. */
    public static LocalDate earliestBookableDate() {
        return LocalDate.now();
    }

    /** Latest bookable date, inclusive: today + {@link #BOOKING_HORIZON}. */
    public static LocalDate latestBookableDate() {
        return LocalDate.now().plus(BOOKING_HORIZON);
    }

    /**
     * Enforces the full booking rule for a visit date (create and update, REST and MCP).
     * A {@code null} date carries no rule to check — the DTO/tool layer decides whether it is required at all.
     *
     * @throws InvalidVisitDateException if the date is before today or beyond the booking horizon
     */
    public static void requireBookable(LocalDate date) {
        if (date == null) {
            return;
        }
        requireNotInThePast(date);
        LocalDate latest = latestBookableDate();
        if (date.isAfter(latest)) {
            throw new InvalidVisitDateException("Visit date " + date + " is more than 1 year in the future");
        }
    }

    /**
     * Enforces only the lower bound. Used where the date identifies an <em>existing</em> upcoming visit
     * (e.g. cancelling one) rather than requesting a new booking slot.
     *
     * @throws InvalidVisitDateException if the date is before today
     */
    public static void requireNotInThePast(LocalDate date) {
        if (date == null) {
            return;
        }
        if (date.isBefore(earliestBookableDate())) {
            throw new InvalidVisitDateException("Visit date must be today or in the future: " + date);
        }
    }
}
