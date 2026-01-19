package nl.saxion.ui;

import java.util.Scanner;

public class InputReader {
    private final Scanner scanner = new Scanner(System.in);

    public int readInt(int min, int max) {
        while (true) {
            String raw = scanner.nextLine();
            try {
                int value = Integer.parseInt(raw.trim());
                if (value < min || value > max) {
                    System.out.print("- Enter a number between " + min + " and " + max + ": ");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.print("- Not a number. Try again: ");
            }
        }
    }

    public String readString() {
        return scanner.nextLine();
    }
}
