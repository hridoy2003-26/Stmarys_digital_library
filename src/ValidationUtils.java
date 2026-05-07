import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class ValidationUtils {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private ValidationUtils() {}

    public static void requireNotBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
    }

    public static int parsePositiveInt(String value, String fieldName) {
        try {
            int number = Integer.parseInt(value.trim());
            if (number <= 0) throw new NumberFormatException();
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a positive numeric value.");
        }
    }

    public static void validateEmail(String email) {
        requireNotBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Email address format is invalid.");
        }
    }

    public static LocalDate parseDate(String date, String fieldName) {
        try {
            return LocalDate.parse(date.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(fieldName + " must use the format YYYY-MM-DD.");
        }
    }

    public static void validateBorrowDates(String borrowDate, String dueDate) {
        LocalDate borrow = parseDate(borrowDate, "Borrow date");
        LocalDate due = parseDate(dueDate, "Due date");
        if (!due.isAfter(borrow)) {
            throw new IllegalArgumentException("Due date must be later than borrow date.");
        }
    }

    public static void validateStatus(String status) {
        requireNotBlank(status, "Status");
        String s = status.trim();
        if (!s.equalsIgnoreCase("Available") && !s.equalsIgnoreCase("Borrowed") &&
            !s.equalsIgnoreCase("Returned") && !s.equalsIgnoreCase("Overdue")) {
            throw new IllegalArgumentException("Status must be Available, Borrowed, Returned, or Overdue.");
        }
    }
}
