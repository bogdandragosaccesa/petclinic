package victor.training.petclinic.rest;

/** Thrown when a visit date falls outside [pet's birth date, today + 1 year]. Maps to HTTP 400. */
public class InvalidVisitDateException extends RuntimeException {
    public InvalidVisitDateException(String message) {
        super(message);
    }
}
