import java.util.*;
import java.time.*;
import java.time.format.DateTimeParseException;

class DateHelper {
    static long calculateNights(LocalDate start, LocalDate end) {
        return java.time.temporal.ChronoUnit.DAYS.between(start, end);
    }
}
