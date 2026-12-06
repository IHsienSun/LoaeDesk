package model;

public class UserValidator {
    // input: firstName
    // output: void
    // Check contain 1-50 characters after trimming surrounding whitespace. Names may contain spaces, hyphens and apostrophes.
    // If fail, throw IllegalArgumentException and error message.
    public static void isValidFirstName(String firstName) {
        String name = firstName.trim();

        if (name.length() < 1 && name.length() > 50) {
            throw new IllegalArgumentException("First name must be between 1 and 50 characters");
        }
        if (!(name.matches("[a-zA-Z '-]+"))){
            throw new IllegalArgumentException("First name must contain only letters or numbers or '- or spaces");
        }
        return;

    }
    // input: lastName
    // output: void
    // Check contain 1-50 characters after trimming surrounding whitespace. Names may contain spaces, hyphens and apostrophes.
    // If fail, throw IllegalArgumentException and error message.
    public static void isValidLastName(String lastName) {
        String name = lastName.trim();
        if (name.length() < 1 && name.length() > 50) {
            throw new IllegalArgumentException("Last name must be between 1 and 50 characters");
        }
        if (!(name.matches("[a-zA-Z '-]+"))){
            throw new IllegalArgumentException("Last name must contain only letters or numbers or '- or spaces");
        }
        return;
    }
    // input: username
    // output: void
    // Check contain 3-20 characters using only letters A–Z/a–z, digits 0–9 and underscores.
    // If fail, throw IllegalArgumentException and error message.
    public static void isValidUsername(String username) {
        String name = username.trim();
        if (!(name.length() >= 3 && name.length() <= 20)){
            throw new IllegalArgumentException("Username must be between 3 and 20 characters");
        }
        if (!(name.matches("[a-zA-Z0-9_]+"))){
            throw new IllegalArgumentException("Username must contain only letters or numbers or _");
        }
        return;
    }
    // input: password
    // output: void
    // Check contain at least 8 characters including an uppercase letter A-Z, a lowercase letter a-z, a digit 0-9 and at least one of: ! @ # $ % ^ & * ? . _ -.
    // If fail, throw IllegalArgumentException and error message.
    public static void isValidPassword(String password) {
        if(!(password.length() >= 8)){
            throw new IllegalArgumentException("Password must more than 8 characters");
        }
        if(!password.matches("[A-Za-z0-9!@#$%^&*?._-]+")){
            throw new IllegalArgumentException("Password must contain only letters or numbers or !@#$%^&*?._-");
        }
        if(!(password.matches(".*[A-Z].*") && password.matches(".*[a-z].*") && password.matches(".*[0-9].*")
                && password.matches(".*[!@#$%^&*?._-].*"))){
            throw new IllegalArgumentException("Password must contain one uppercase letters, one lowercase letter, one number, and one special character");
        }
        return;
    }
}
