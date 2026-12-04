package br.com.investcontrol.presentation.shared;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * Text interface on the regular terminal: numbered menus, tables, typed input and messages.
 * Type the number of an option, press Enter or type 0 to go back, and type "voltar" to cancel a field.
 */
public class Console {

    private static final int MAX_WIDTH = 110;
    private static final int MIN_COLUMN = 8;
    private static final int GAP = 2;
    private static final String BACK_WORD = "voltar";

    private final BufferedReader in;
    private final PrintStream out;
    private final List<String> messages = new ArrayList<>();
    private String title = "";

    public Console(InputStream in, PrintStream out) {
        this.in = new BufferedReader(new InputStreamReader(in, inputCharset()));
        this.out = out;
    }

    /** Queues a message to be shown with the next screen. */
    public void show(String text) {
        messages.add(text);
    }

    /**
     * Shows a hint line and the numbered options, and returns the chosen index (0-based),
     * or -1 when the user goes back.
     */
    public int menu(String title, String hint, List<String> options) {
        this.title = title;
        List<String> body = new ArrayList<>();
        body.add(hint);
        body.add("");
        for (int i = 0; i < options.size(); i++) {
            body.add((i + 1) + ") " + options.get(i));
        }
        while (true) {
            draw(body);
            String answer = ask("Opção (número, Enter ou 0 para voltar): ");
            if (answer.isEmpty() || answer.equals("0")) {
                return -1;
            }
            int choice = numberOf(answer, options.size());
            if (choice > 0) {
                return choice - 1;
            }
            show("Opção inválida.");
        }
    }

    /** Reads one line of text. Typing "voltar" throws InputCancelledException so the menu can go back. */
    public String read(String label) {
        draw(List.of());
        String answer = ask(label + " (ou 'voltar' para cancelar): ");
        if (answer.equalsIgnoreCase(BACK_WORD)) {
            throw new InputCancelledException();
        }
        return answer;
    }

    /** Yes/no question: s or y (also sim/yes) confirms, anything else declines. */
    public boolean confirm(String question) {
        draw(List.of(question));
        String answer = ask("[S/N]: ").toLowerCase(Locale.ROOT);
        return answer.equals("s") || answer.equals("sim") || answer.equals("y") || answer.equals("yes");
    }

    /**
     * Shows pages of items as a numbered table; typing an item's number picks it, and 0 returns empty.
     * A single match is picked directly, so the user is never asked for a number that has only one option.
     */
    public <T> Optional<T> choosePaged(String title, String emptyMessage, List<String> headers,
                                       IntFunction<List<T>> fetchPage, Function<T, List<String>> row) {
        return paged(title, emptyMessage, headers, fetchPage, row, true);
    }

    /** Shows pages of items as a table for reading only; 0 (or Enter) goes back. */
    public <T> void showPaged(String title, String emptyMessage, List<String> headers,
                              IntFunction<List<T>> fetchPage, Function<T, List<String>> row) {
        paged(title, emptyMessage, headers, fetchPage, row, false);
    }

    private <T> Optional<T> paged(String title, String emptyMessage, List<String> headers,
                                  IntFunction<List<T>> fetchPage, Function<T, List<String>> row,
                                  boolean selectable) {
        int page = 1;
        List<T> items = fetchPage.apply(page);
        if (items.isEmpty()) {
            show(emptyMessage);
            return Optional.empty();
        }
        if (selectable && items.size() == 1) {
            return Optional.of(items.get(0));
        }
        while (true) {
            this.title = title + " (página " + page + ")";
            List<String> tableHeaders = new ArrayList<>();
            if (selectable) {
                tableHeaders.add("Nº");
            }
            tableHeaders.addAll(headers);
            List<List<String>> rows = new ArrayList<>();
            for (int i = 0; i < items.size(); i++) {
                List<String> cells = new ArrayList<>();
                if (selectable) {
                    cells.add(String.valueOf(i + 1));
                }
                cells.addAll(row.apply(items.get(i)));
                rows.add(cells);
            }
            draw(table(tableHeaders, rows, MAX_WIDTH));

            String prompt = selectable
                    ? "Nº para escolher, N próxima página, P página anterior, 0 para voltar: "
                    : "N próxima página, P página anterior, 0 para voltar: ";
            String answer = ask(prompt).toLowerCase(Locale.ROOT);
            if (answer.isEmpty() || answer.equals("0")) {
                return Optional.empty();
            }
            int direction = 0;
            if (answer.equals("n")) {
                direction = 1;
            } else if (answer.equals("p")) {
                direction = -1;
            } else if (selectable && numberOf(answer, items.size()) > 0) {
                return Optional.of(items.get(numberOf(answer, items.size()) - 1));
            } else {
                show("Opção inválida.");
                continue;
            }
            if (page + direction < 1) {
                show("Você já está na primeira página.");
                continue;
            }
            List<T> next = fetchPage.apply(page + direction);
            if (next.isEmpty()) {
                show("Não há mais resultados.");
            } else {
                page += direction;
                items = next;
            }
        }
    }

    /**
     * Formats a header, a separator and the rows with aligned columns that fit the width.
     * The widest columns are shortened first when the line is too wide.
     */
    static List<String> table(List<String> headers, List<List<String>> rows, int available) {
        int count = headers.size();
        int[] widths = new int[count];
        for (int c = 0; c < count; c++) {
            widths[c] = headers.get(c).length();
            for (List<String> row : rows) {
                widths[c] = Math.max(widths[c], row.get(c).length());
            }
        }
        while (totalWidth(widths) > available) {
            int widest = 0;
            for (int c = 1; c < count; c++) {
                if (widths[c] > widths[widest]) {
                    widest = c;
                }
            }
            if (widths[widest] <= MIN_COLUMN) {
                break;
            }
            widths[widest]--;
        }
        List<String> lines = new ArrayList<>();
        lines.add(line(headers, widths));
        lines.add("-".repeat(Math.min(available, totalWidth(widths))));
        for (List<String> row : rows) {
            lines.add(line(row, widths));
        }
        return lines;
    }

    private static int totalWidth(int[] widths) {
        int total = 0;
        for (int w : widths) {
            total += w;
        }
        return total + GAP * (widths.length - 1);
    }

    private static String line(List<String> cells, int[] widths) {
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < widths.length; c++) {
            sb.append(pad(cells.get(c), widths[c]));
            if (c < widths.length - 1) {
                sb.append(" ".repeat(GAP));
            }
        }
        return sb.toString();
    }

    /** Returns the number typed by the user if it is between 1 and max, otherwise -1. */
    private static int numberOf(String answer, int max) {
        if (!answer.matches("\\d{1,6}")) {
            return -1;
        }
        int number = Integer.parseInt(answer);
        return number >= 1 && number <= max ? number : -1;
    }

    /** Prints the title line, the body and any pending messages. */
    private void draw(List<String> body) {
        out.println();
        out.println("=== InvestControl > " + title + " ===");
        out.println();
        body.forEach(out::println);
        for (String message : messages) {
            out.println("! " + message);
        }
    }

    /** Prints the prompt, reads one line and clears the pending messages. */
    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        String line;
        try {
            line = in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (line == null) {
            throw new UncheckedIOException(new IOException("Entrada encerrada"));
        }
        messages.clear();
        return line.strip();
    }

    /**
     * Charset used to decode typed text: the console's own charset when Java knows it, so accents typed
     * in the terminal arrive correctly.
     */
    private static Charset inputCharset() {
        String name = System.getProperty("stdin.encoding");
        return name != null ? Charset.forName(name) : Charset.defaultCharset();
    }

    private static String fit(String text, int width) {
        if (width <= 0) {
            return "";
        }
        return text.length() <= width ? text : text.substring(0, Math.max(0, width - 3)) + "...";
    }

    private static String pad(String text, int width) {
        String fitted = fit(text, width);
        return fitted + " ".repeat(Math.max(0, width - fitted.length()));
    }
}
