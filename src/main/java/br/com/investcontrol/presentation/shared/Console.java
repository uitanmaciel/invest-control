package br.com.investcontrol.presentation.shared;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.IntFunction;

/** Text input and output on the terminal. */
public class Console {

    private final Scanner scanner = new Scanner(System.in);

    /** Throws when the input ends, so menus stop instead of repeating forever. */
    public String read(String label) {
        System.out.print(label + ": ");
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine().trim();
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

    /** Lists pages of items and returns the one picked, or empty. Asks before each next page. */
    public <T> Optional<T> choosePaged(String emptyMessage, IntFunction<List<T>> fetchPage, int pageSize,
                                       Function<T, String> description) {
        int page = 1;
        while (true) {
            List<T> items = fetchPage.apply(page);
            if (items.isEmpty()) {
                show(page == 1 ? emptyMessage : "Não há mais resultados.");
                return Optional.empty();
            }
            Optional<T> chosen = choose(items, description);
            if (chosen.isPresent() || items.size() < pageSize || !confirm("Ver próxima página?")) {
                return chosen;
            }
            page++;
        }
    }

    /** Shows every page of items, asking before each next page. */
    public <T> void showPaged(String emptyMessage, IntFunction<List<T>> fetchPage, int pageSize,
                              Function<T, String> description) {
        int page = 1;
        while (true) {
            List<T> items = fetchPage.apply(page);
            if (items.isEmpty()) {
                show(page == 1 ? emptyMessage : "Não há mais resultados.");
                return;
            }
            items.forEach(item -> show(description.apply(item)));
            if (items.size() < pageSize || !confirm("Ver próxima página?")) {
                return;
            }
            page++;
        }
    }
}
