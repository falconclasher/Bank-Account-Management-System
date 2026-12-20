package util;

import exception.InvalidInputException;

/** Input validation helpers used by the service layer and the GUI. */
public final class Validator {
    private Validator() {
    }

    public static void validateName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Please enter the customer name.");
        }
        if (!name.trim().matches("^[\\p{L} .'-]{3,}$")) {
            throw new InvalidInputException("Name must have at least 3 letters (letters and spaces only).");
        }
    }

    public static void validateEmail(String email) throws InvalidInputException {
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidInputException("Please enter the email address.");
        }
        if (!email.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new InvalidInputException("Please enter a valid email address (example: name@mail.com).");
        }
    }

    public static void validatePhone(String phone) throws InvalidInputException {
        if (phone == null || phone.trim().isEmpty()) {
            throw new InvalidInputException("Please enter the phone number.");
        }
        if (!phone.trim().matches("^\\+?\\d{10,14}$")) {
            throw new InvalidInputException("Phone number must have 10 to 14 digits (example: 01712345678).");
        }
    }

    public static void validatePin(String pin) throws InvalidInputException {
        if (pin == null || !pin.matches("^\\d{4}$")) {
            throw new InvalidInputException("PIN must be exactly 4 digits.");
        }
    }

    public static double parseAmount(String text) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException("Please enter the amount.");
        }
        try {
            return Double.parseDouble(text.trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            throw new InvalidInputException("Please enter a valid amount (numbers only).");
        }
    }
}
