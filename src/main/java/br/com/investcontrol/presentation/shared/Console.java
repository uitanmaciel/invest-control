package br.com.investcontrol.presentation.shared;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalPosition;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * Full-screen keyboard interface on top of a Lanterna screen: menus, tables, text input and messages.
 * Every method redraws the whole screen. Esc always means "go back".
 */
public class Console {

    private static final int LEFT = 2;
    private static final int TOP = 2;
    private static final int GAP = 2;
    private static final int MIN_COLUMN = 8;
    private static final String MENU_FOOTER =
            "Setas para escolher  •  Enter para abrir  •  número para atalho  •  Esc para voltar";
    private static final String LIST_FOOTER =
            "Setas para escolher  •  Enter para selecionar  •  N próxima página  •  P página anterior  •  Esc para voltar";
    private static final String BROWSE_FOOTER =
            "Setas para navegar  •  N próxima página  •  P página anterior  •  Esc para voltar";
    private static final String INPUT_FOOTER = "Enter para confirmar  •  Esc para cancelar";
    private static final String CONFIRM_FOOTER = "S para sim  •  N para não";

    private final Screen screen;
    private final List<String> messages = new ArrayList<>();
    private String title = "";

    public Console(Screen screen) {
        this.screen = screen;
    }

    /** Queues a message to be shown on the next screen; it disappears after the next key. */
    public void show(String text) {
        messages.add(text);
    }

    /**
     * Shows a hint line and the options, and returns the chosen index (0-based), or -1 when the user goes back.
     */
    public int menu(String title, String hint, List<String> options) {
        this.title = title;
        int selected = 0;
        while (true) {
            List<String> body = new ArrayList<>();
            body.add(hint);
            body.add("");
            for (int i = 0; i < options.size(); i++) {
                body.add((i + 1) + ") " + options.get(i));
            }
            render(body, selected + 2, 1, MENU_FOOTER, null);
            KeyStroke key = next();
            switch (key.getKeyType()) {
                case ArrowUp -> selected = Math.max(0, selected - 1);
                case ArrowDown -> selected = Math.min(options.size() - 1, selected + 1);
                case Enter -> {
                    return selected;
                }
                case Escape -> {
                    return -1;
                }
                case Character -> {
                    char c = key.getCharacter();
                    if (c == '0') {
                        return -1;
                    }
                    if (c >= '1' && c <= '0' + Math.min(options.size(), 9)) {
                        return c - '1';
                    }
                }
                default -> {
                }
            }
        }
    }

    /** Reads one line of text. Esc throws InputCancelledException so the menu can go back. */
    public String read(String label) {
        StringBuilder buffer = new StringBuilder();
        while (true) {
            String line = label + ": " + buffer;
            TerminalPosition cursor = new TerminalPosition(LEFT + line.length(), TOP);
            render(List.of(line), -1, 0, INPUT_FOOTER, cursor);
            KeyStroke key = next();
            switch (key.getKeyType()) {
                case Character -> buffer.append(key.getCharacter());
                case Backspace -> {
                    if (!buffer.isEmpty()) {
                        buffer.deleteCharAt(buffer.length() - 1);
                    }
                }
                case Enter -> {
                    return buffer.toString().trim();
                }
                case Escape -> throw new InputCancelledException();
                default -> {
                }
            }
        }
    }

    /** Yes/no question: S or Y confirms, anything else declines. */
    public boolean confirm(String question) {
        render(List.of(question), -1, 0, CONFIRM_FOOTER, null);
        KeyStroke key = next();
        return key.getKeyType() == KeyType.Character && "sSyY".indexOf(key.getCharacter()) >= 0;
    }

    /**
     * Shows pages of items as a table; Enter picks one and Esc returns empty. A single match is picked
     * directly, so the user is never asked for a number that has only one option.
     */
    public <T> Optional<T> choosePaged(String title, String emptyMessage, List<String> headers,
                                       IntFunction<List<T>> fetchPage, Function<T, List<String>> row) {
        return paged(title, emptyMessage, headers, fetchPage, row, true);
    }

    /** Shows pages of items as a table for reading only; Esc goes back. */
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
        int selected = 0;
        while (true) {
            this.title = title + " (página " + page + ")";
            List<List<String>> rows = new ArrayList<>();
            for (T item : items) {
                rows.add(row.apply(item));
            }
            List<String> lines = table(headers, rows, columns() - LEFT * 2);
            render(lines, selectable ? selected + 2 : -1, 2,
                    selectable ? LIST_FOOTER : BROWSE_FOOTER, null);
            KeyStroke key = next();
            int direction = 0;
            switch (key.getKeyType()) {
                case ArrowUp -> selected = Math.max(0, selected - 1);
                case ArrowDown -> selected = Math.min(items.size() - 1, selected + 1);
                case Enter -> {
                    if (selectable) {
                        return Optional.of(items.get(selected));
                    }
                }
                case Escape -> {
                    return Optional.empty();
                }
                case PageDown -> direction = 1;
                case PageUp -> direction = -1;
                case Character -> {
                    char c = key.getCharacter();
                    if (c == 'n' || c == 'N') {
                        direction = 1;
                    } else if (c == 'p' || c == 'P') {
                        direction = -1;
                    }
                }
                default -> {
                }
            }
            if (direction != 0 && page + direction >= 1) {
                List<T> next = fetchPage.apply(page + direction);
                if (next.isEmpty()) {
                    show("Não há mais resultados.");
                } else {
                    page += direction;
                    items = next;
                    selected = 0;
                }
            }
        }
    }

    /**
     * Formats a header, a separator and the rows with aligned columns that fit the width.
     * The widest columns are shortened first when the screen is too narrow.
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

    private int columns() {
        return screen.getTerminalSize().getColumns();
    }

    /**
     * Draws the header, the body (with an optional highlighted row), messages and the footer.
     * The first {@code headerRows} body lines are drawn as table headings.
     */
    private void render(List<String> body, int highlighted, int headerRows, String footer, TerminalPosition cursor) {
        try {
            screen.clear();
            TextGraphics g = screen.newTextGraphics();
            int columns = columns();
            int rows = screen.getTerminalSize().getRows();

            g.setForegroundColor(TextColor.ANSI.WHITE).setBackgroundColor(TextColor.ANSI.BLUE)
                    .enableModifiers(SGR.BOLD);
            g.putString(0, 0, pad(" InvestControl  ›  " + title, columns));
            g.disableModifiers(SGR.BOLD);
            g.setBackgroundColor(TextColor.ANSI.DEFAULT).setForegroundColor(TextColor.ANSI.DEFAULT);

            int width = columns - LEFT * 2;
            int bodyLimit = rows - TOP - 5;
            for (int i = 0; i < body.size() && i < bodyLimit; i++) {
                int row = TOP + i;
                if (i == highlighted) {
                    g.setBackgroundColor(TextColor.ANSI.CYAN).setForegroundColor(TextColor.ANSI.BLACK);
                    g.putString(LEFT, row, pad(body.get(i), width));
                } else if (i < headerRows) {
                    g.setForegroundColor(TextColor.ANSI.CYAN).enableModifiers(SGR.BOLD);
                    g.putString(LEFT, row, fit(body.get(i), width));
                    g.disableModifiers(SGR.BOLD);
                } else {
                    g.putString(LEFT, row, fit(body.get(i), width));
                }
                g.setBackgroundColor(TextColor.ANSI.DEFAULT).setForegroundColor(TextColor.ANSI.DEFAULT);
            }

            g.setForegroundColor(TextColor.ANSI.YELLOW);
            int from = Math.max(0, messages.size() - 2);
            for (int i = from; i < messages.size(); i++) {
                g.putString(LEFT, rows - 4 + (i - from), fit(messages.get(i), width));
            }

            g.setForegroundColor(TextColor.ANSI.CYAN);
            g.putString(LEFT, rows - 1, fit(footer, columns - LEFT));

            screen.setCursorPosition(cursor);
            screen.refresh();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Waits for a key. Messages are cleared once the user has seen a screen and pressed a key. */
    private KeyStroke next() {
        try {
            KeyStroke key = screen.readInput();
            messages.clear();
            return key;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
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
