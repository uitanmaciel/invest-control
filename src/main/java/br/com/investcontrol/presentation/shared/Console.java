package br.com.investcontrol.presentation.shared;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

/** Text input and output on the terminal. */
public class Console {

    private final Scanner scanner = new Scanner(System.in);

    public String read(String label) {
        System.out.print(label + ": ");
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    public int readOption(String label) {
        try {
            return Integer.parseInt(read(label));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public void show(String text) {
        System.out.println(text);
    }

    public boolean confirm(String question) {
        return read(question + " (s/n)").equalsIgnoreCase("s");
    }

    /** Shows the numbered list and returns the chosen item, or empty if the user does not pick a valid one. */
    public <T> Optional<T> choose(List<T> items, Function<T, String> description) {
        for (int i = 0; i < items.size(); i++) {
            show((i + 1) + ") " + description.apply(items.get(i)));
        }
        int choice = readOption("Número do item (0 para cancelar)");
        return choice >= 1 && choice <= items.size() ? Optional.of(items.get(choice - 1)) : Optional.empty();
    }
}
