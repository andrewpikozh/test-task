package org.example;

import java.util.Scanner;

public class GroupIdentifier {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Deterministic Group Assigner");
        System.out.println("Enter a 64-bit signed long value (type 'exit' to quit)");

        while (true) {
            System.out.print("> ");

            String input = scanner.nextLine().trim();

            if ("exit".equalsIgnoreCase(input)) {
                break;
            }

            try {
                long value = Long.parseLong(input);

                String group = toGroup(value);

                System.out.println("Signed value     : " + value);
                System.out.println("Assigned group   : " + group);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid 64-bit long.");
            }

            System.out.println();
        }

        scanner.close();
    }

    /**
     * @param hashedIdentifier A 64-bit hash
     * @return The group name ("A", "B", "C", or "D"), or null if no group matches.
     */
    public static String toGroup(long hashedIdentifier) {
        final var result = (hashedIdentifier - (double) Long.MIN_VALUE) / Math.pow(2, 64);

        if (result >= 0.0 && result < 0.1) {
            return "A";
        } else if (result < 0.4) {
            return "B";
        } else if (result < 0.65) {
            return "C";
        } else if (result < 1.0) {
            return "D";
        }

        return null;
    }
}