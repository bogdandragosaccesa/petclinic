package victor.training.petclinic.domain;

/**
 * Thrown when a visit date falls outside [today, today + {@link VisitDatePolicy#BOOKING_HORIZON}]. Maps to HTTP 400
 * on the REST path (see {@code rest.error.ExceptionControllerAdvice}) and to a tool error on the MCP path.
 * <p>
 * Extends {@link IllegalArgumentException} so the MCP transport keeps reporting it the way it always did — the
 * tool contract there is "bad argument", and callers assert on that.
 */
public class InvalidVisitDateException extends IllegalArgumentException {
    public InvalidVisitDateException(String message) {
        super(message);
    }
}
