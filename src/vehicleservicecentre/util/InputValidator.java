package vehicleservicecentre.util;

import java.time.Year;
import java.util.regex.Pattern;

public final class InputValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern ALPHANUMERIC_UNDERSCORE = Pattern.compile("^[A-Za-z0-9_]+$");

    private InputValidator() {
    }

    public static boolean isNonEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isPhoneValid(String phone) {
        return isNonEmpty(phone) && phone.trim().matches("\\d{10,15}");
    }

    public static boolean isEmailValid(String email) {
        if (email == null || email.trim().isEmpty()) {
            return true;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isUsernameValid(String username) {
        if (!isNonEmpty(username)) {
            return false;
        }
        String v = username.trim();
        return v.length() >= 4 && v.length() <= 30 && ALPHANUMERIC_UNDERSCORE.matcher(v).matches();
    }

    public static boolean isPasswordValid(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isVehicleYearValid(int year) {
        int currentYear = Year.now().getValue();
        return year >= 1900 && year <= currentYear + 1;
    }
}
