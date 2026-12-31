package za.co.wattwise.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputHelper {

    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    //Read a non-empty String
    public String readString(String prompt) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            }

            System.out.println(
                    "Input cannot be empty. Please try again."
            );
        }
    }

    //Read a valid integer
    public int readInt(String prompt) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {

                return Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Please enter a whole number."
                );
            }
        }
    }

    //Read an integer within a range
    public int readIntInRange(String prompt, int minimum, int maximum) {

        if (minimum > maximum) {
            throw new IllegalArgumentException("Minimum cannot be greater than maximum.");
        }

        while (true) {

            int value = readInt(prompt);

            if (value >= minimum && value <= maximum) {
                return value;
            }

            System.out.println("Please enter a number between " + minimum + " and " + maximum + ".");
        }
    }

    //Read a BigDecimal
    public BigDecimal readBigDecimal(String prompt) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {

                return new BigDecimal(input);

            } catch (NumberFormatException e) {

                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    //Read a positive BigDecimal
    public BigDecimal readPositiveBigDecimal(String prompt) {

        while (true) {

            BigDecimal value = readBigDecimal(prompt);

            if (value.compareTo(BigDecimal.ZERO) > 0) {
                return value;
            }

            System.out.println("Please enter a number greater than zero.");
        }
    }

    //Read a LocalDate
    public LocalDate readLocalDate(String prompt) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {

                return LocalDate.parse(input);

            } catch (DateTimeParseException e) {

                System.out.println("Invalid date. Please use YYYY-MM-DD.");
            }
        }
    }
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        InputHelper inputHelper =
                new InputHelper(scanner);

        String description = inputHelper.readString(
                "Enter description: "
        );

        int choice = inputHelper.readInt(
                "Enter an integer: "
        );

        int month = inputHelper.readIntInRange(
                "Enter month (1-12): ",
                1,
                12
        );

        BigDecimal decimal = inputHelper.readBigDecimal(
                "Enter decimal number: "
        );

        BigDecimal amount =
                inputHelper.readPositiveBigDecimal(
                        "Enter purchase amount (R): "
                );

        LocalDate date = inputHelper.readLocalDate(
                "Enter date (YYYY-MM-DD): "
        );

        System.out.println();
        System.out.println("----- VALIDATED VALUES -----");
        System.out.println("Description: " + description);
        System.out.println("Integer: " + choice);
        System.out.println("Month: " + month);
        System.out.println("Decimal: " + decimal);
        System.out.println("Amount: R" + amount);
        System.out.println("Date: " + date);
        System.out.println("----------------------------");

        scanner.close();
    }
}