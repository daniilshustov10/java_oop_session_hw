package com.finance.cli;

import java.math.BigDecimal;
import java.util.Scanner;

public final class ConsoleInputReader {
    private static final Scanner SCANNER = new Scanner(System.in);

    private ConsoleInputReader() {}

    public static String readString(String message) {
        System.out.print(message);

        return SCANNER.nextLine();
    }

    public static int readInt(String message) {
        while (true) {
            final String value = readString(message).trim();

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число");
            }
        }
    }

    public static BigDecimal readBigDecimal(String message) {
        while (true) {
            final String value = readString(message)
                    .trim()
                    .replace(',', '.');

            try {
                return new BigDecimal(value);
            } catch (NumberFormatException e) {
                System.out.println("Введите корректное число");
            }
        }
    }
}
