package com.quizsystem.util;

public final class InputValidator {
    private InputValidator() {
    }

    public static String readRequiredText(TimedInput input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.readLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public static int readInt(TimedInput input, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String value = input.readLine().trim();
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.printf("Enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    public static char readOption(TimedInput input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.readLine().trim().toUpperCase();
            if (value.matches("[ABCD]")) {
                return value.charAt(0);
            }
            System.out.println("Invalid option. Enter A, B, C, or D.");
        }
    }

    public static boolean confirm(TimedInput input, String prompt) {
        while (true) {
            System.out.print(prompt + " (Y/N): ");
            String value = input.readLine().trim().toUpperCase();
            if ("Y".equals(value) || "YES".equals(value)) {
                return true;
            }
            if ("N".equals(value) || "NO".equals(value)) {
                return false;
            }
            System.out.println("Please enter Y or N.");
        }
    }
}
