package com.quizsystem.util;

import java.util.Scanner;

public final class ConsoleUtil {
    private ConsoleUtil() {
    }

    public static String readRequiredText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("Enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    public static char readOption(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.matches("[ABCD]")) {
                return input.charAt(0);
            }
            System.out.println("Invalid option. Enter A, B, C, or D.");
        }
    }

    public static boolean confirm(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " (Y/N): ");
            String input = scanner.nextLine().trim().toUpperCase();
            if ("Y".equals(input) || "YES".equals(input)) {
                return true;
            }
            if ("N".equals(input) || "NO".equals(input)) {
                return false;
            }
            System.out.println("Please enter Y or N.");
        }
    }
}
